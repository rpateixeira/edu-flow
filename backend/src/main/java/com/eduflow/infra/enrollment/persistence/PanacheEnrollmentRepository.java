package com.eduflow.infra.enrollment.persistence;

import com.eduflow.domain.enrollment.Enrollment;
import com.eduflow.domain.enrollment.EnrollmentRepository;
import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import java.util.List;

@ApplicationScoped
public class PanacheEnrollmentRepository implements EnrollmentRepository {
    @Override
    public List<EnrollmentDetails> findAll() {
        return EnrollmentEntity.<EnrollmentEntity>list("order by enrollmentDate desc, id desc").stream()
                .map(this::details)
                .toList();
    }

    @Override
    public EnrollmentDetails findById(long id) {
        EnrollmentEntity entity = EnrollmentEntity.findById(id);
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
        ChildEntity child = ChildEntity.findById(id);
        return child == null ? null : new Child(child.id, child.status, !child.guardians.isEmpty());
    }

    @Override
    public ClassGroup lockClassGroup(long id) {
        ClassGroupEntity group = ClassGroupEntity.<ClassGroupEntity>find("id = ?1", id)
                .withLock(LockModeType.PESSIMISTIC_WRITE)
                .firstResult();
        if (group == null) {
            throw DomainException.notFound("Turma não encontrada.");
        }
        return new ClassGroup(group.id, group.status, group.capacity);
    }

    @Override
    public Enrollment findEnrollmentForUpdate(long id) {
        EnrollmentEntity entity = EnrollmentEntity.<EnrollmentEntity>find("id = ?1", id)
                .withLock(LockModeType.PESSIMISTIC_WRITE)
                .firstResult();
        if (entity == null) {
            throw DomainException.notFound("Matrícula não encontrada.");
        }
        return Enrollment.reconstitute(
                entity.id, entity.child.id, entity.classGroup.id, entity.academicYear, entity.enrollmentDate, entity.status);
    }

    @Override
    public long countActive(long classGroupId, int academicYear) {
        return EnrollmentEntity.count("classGroup.id = ?1 and academicYear = ?2 and status = ?3",
                classGroupId, academicYear, EnrollmentStatus.ACTIVE);
    }

    @Override
    public long countByStatus(EnrollmentStatus status) {
        return EnrollmentEntity.count("status = ?1", status);
    }

    @Override
    public boolean hasActiveEnrollment(long childId, long classGroupId, int academicYear) {
        return EnrollmentEntity.count("child.id = ?1 and classGroup.id = ?2 and academicYear = ?3 and status = ?4",
                childId, classGroupId, academicYear, EnrollmentStatus.ACTIVE) > 0;
    }

    @Override
    public long add(Enrollment enrollment) {
        EnrollmentEntity entity = new EnrollmentEntity();
        entity.child = ChildEntity.findById(enrollment.childId());
        entity.classGroup = ClassGroupEntity.findById(enrollment.classGroupId());
        entity.academicYear = enrollment.academicYear();
        entity.enrollmentDate = enrollment.enrollmentDate();
        entity.status = enrollment.status();
        entity.persist();
        return entity.id;
    }

    @Override
    public void updateStatus(long enrollmentId, EnrollmentStatus status) {
        EnrollmentEntity entity = EnrollmentEntity.findById(enrollmentId);
        entity.status = status;
    }
}
