package com.eduflow.infra.student.persistence;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.student.StudentRepository;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import com.eduflow.infra.shared.persistence.JpaQueries;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Repository
public class JpaStudentRepository implements StudentRepository {
    private final JpaQueries jpa;

    public JpaStudentRepository(JpaQueries jpa) {
        this.jpa = jpa;
    }

    @Override
    public Child child(long id) {
        ChildEntity entity = jpa.find(ChildEntity.class, id);
        return entity == null ? null : mapChild(entity);
    }

    @Override
    public List<Child> children() {
        return jpa.list(ChildEntity.class, "order by fullName").stream().map(this::mapChild).toList();
    }

    @Override
    public Guardian guardian(long id) {
        GuardianEntity entity = jpa.find(GuardianEntity.class, id);
        if (entity == null) {
            return null;
        }
        List<Child> children = jpa.list(ChildEntity.class, "order by fullName").stream()
                .filter(child -> child.guardians.contains(entity)).map(this::mapChild).toList();
        return new Guardian(entity.id, entity.fullName, entity.relationship, entity.phone, entity.email, children);
    }

    @Override
    public List<GuardianSummary> guardians() {
        return jpa.list(GuardianEntity.class, "order by fullName").stream()
                .map(guardian -> new GuardianSummary(guardian.id, guardian.fullName, guardian.relationship)).toList();
    }

    @Override
    public long addChild(String name, LocalDate birthDate, ActiveStatus status) {
        ChildEntity entity = new ChildEntity();
        entity.fullName = name;
        entity.birthDate = birthDate;
        entity.status = status;
        jpa.persist(entity);
        return entity.id;
    }

    @Override
    public void updateChild(long id, String name, LocalDate birthDate, ActiveStatus status) {
        ChildEntity entity = jpa.find(ChildEntity.class, id);
        entity.fullName = name;
        entity.birthDate = birthDate;
        entity.status = status;
    }

    @Override
    public long addGuardian(String name, String relationship, String phone, String email) {
        GuardianEntity entity = new GuardianEntity();
        entity.fullName = name;
        entity.relationship = relationship;
        entity.phone = phone;
        entity.email = email;
        jpa.persist(entity);
        return entity.id;
    }

    @Override
    public void updateGuardian(long id, String name, String relationship, String phone, String email) {
        GuardianEntity entity = jpa.find(GuardianEntity.class, id);
        entity.fullName = name;
        entity.relationship = relationship;
        entity.phone = phone;
        entity.email = email;
    }

    @Override
    public boolean linkGuardian(long childId, long guardianId) {
        ChildEntity child = jpa.find(ChildEntity.class, childId);
        GuardianEntity guardian = jpa.find(GuardianEntity.class, guardianId);
        return child.guardians.add(guardian);
    }

    @Override
    public void replaceGuardian(long childId, long guardianId) {
        ChildEntity child = jpa.findForUpdate(ChildEntity.class, childId);
        GuardianEntity guardian = jpa.find(GuardianEntity.class, guardianId);
        child.guardians.clear();
        child.guardians.add(guardian);
    }

    private Child mapChild(ChildEntity child) {
        EnrollmentEntity latest = jpa.list(EnrollmentEntity.class, 
                "child.id = ?1 order by enrollmentDate desc, id desc", child.id).stream().findFirst().orElse(null);
        List<GuardianSummary> guardians = child.guardians.stream()
                .sorted(Comparator.comparing(guardian -> guardian.fullName))
                .map(guardian -> new GuardianSummary(guardian.id, guardian.fullName, guardian.relationship)).toList();
        return new Child(child.id, child.fullName, child.birthDate, child.status,
                latest == null ? null : latest.classGroup.name, latest == null ? null : latest.status, guardians);
    }
}
