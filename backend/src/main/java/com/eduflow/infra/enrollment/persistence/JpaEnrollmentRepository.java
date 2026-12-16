package com.eduflow.infra.enrollment.persistence;

import com.eduflow.domain.enrollment.Enrollment;
import com.eduflow.domain.enrollment.EnrollmentRepository;
import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import com.eduflow.infra.shared.persistence.JpaQueries;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class JpaEnrollmentRepository implements EnrollmentRepository {
    private final JpaQueries jpa;

    public JpaEnrollmentRepository(JpaQueries jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<EnrollmentDetails> findAll() {
        return jpa.list(EnrollmentEntity.class, "order by enrollmentDate desc, id desc").stream()
                .map(this::details)
                .toList();
    }

    @Override
    public EnrollmentDetails findById(long id) {
        EnrollmentEntity entity = jpa.find(EnrollmentEntity.class, id);
        if (entity == null) {
            throw DomainException.notFound("Matrícula não encontrada.");
        }
        return details(entity);
    }

    private EnrollmentDetails details(EnrollmentEntity entity) {
        return new EnrollmentDetails(
                entity.id, entity.child.id, entity.child.fullName, entity.classGroup.id, entity.classGroup.name,
                entity.academicYear, entity.enrollmentDate, entity.status);
    }

    @Override
    public Child findChild(long id) {
        ChildEntity child = jpa.find(ChildEntity.class, id);
        return child == null ? null : new Child(child.id, child.status, !child.guardians.isEmpty());
    }

    @Override
    public ClassGroup lockClassGroup(long id) {
        ClassGroupEntity group = jpa.findForUpdate(ClassGroupEntity.class, id);
        if (group == null) {
            throw DomainException.notFound("Turma não encontrada.");
        }
        return new ClassGroup(group.id, group.status, group.capacity);
    }

    @Override
    public Enrollment findEnrollmentForUpdate(long id) {
        EnrollmentEntity entity = jpa.findForUpdate(EnrollmentEntity.class, id);
        if (entity == null) {
            throw DomainException.notFound("Matrícula não encontrada.");
        }
        return Enrollment.reconstitute(
                entity.id, entity.child.id, entity.classGroup.id, entity.academicYear, entity.enrollmentDate, entity.status);
    }

    @Override
    public long countActive(long classGroupId, int academicYear) {
        return jpa.count(EnrollmentEntity.class, "classGroup.id = ?1 and academicYear = ?2 and status = ?3",
                classGroupId, academicYear, EnrollmentStatus.ACTIVE);
    }

    @Override
    public long countByStatus(EnrollmentStatus status) {
        return jpa.count(EnrollmentEntity.class, "status = ?1", status);
    }

    @Override
    public boolean hasActiveEnrollment(long childId, long classGroupId, int academicYear) {
        return jpa.count(EnrollmentEntity.class, "child.id = ?1 and classGroup.id = ?2 and academicYear = ?3 and status = ?4",
                childId, classGroupId, academicYear, EnrollmentStatus.ACTIVE) > 0;
    }

    @Override
    public long add(Enrollment enrollment) {
        EnrollmentEntity entity = new EnrollmentEntity();
        entity.child = jpa.find(ChildEntity.class, enrollment.childId());
        entity.classGroup = jpa.find(ClassGroupEntity.class, enrollment.classGroupId());
        entity.academicYear = enrollment.academicYear();
        entity.enrollmentDate = enrollment.enrollmentDate();
        entity.status = enrollment.status();
        jpa.persist(entity);
        return entity.id;
    }

    @Override
    public void updateStatus(long enrollmentId, EnrollmentStatus status) {
        EnrollmentEntity entity = jpa.find(EnrollmentEntity.class, enrollmentId);
        entity.status = status;
    }
}
