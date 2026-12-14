package com.eduflow.domain.enrollment;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.DomainRules;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import java.time.LocalDate;
import java.util.Objects;

public final class EnrollmentService {
    private final EnrollmentRepository repository;

    public EnrollmentService(EnrollmentRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public long enroll(long childId, long classGroupId, int academicYear) {
        EnrollmentRepository.Child child = repository.findChild(childId);
        EnrollmentRepository.ClassGroup group = repository.lockClassGroup(classGroupId);
        ensureEligible(child, group, academicYear);
        return repository.add(Enrollment.start(child.id(), group.id(), academicYear, LocalDate.now()));
    }

    public long transfer(long id, long classGroupId, int academicYear) {
        Enrollment current = repository.findEnrollmentForUpdate(id);
        EnrollmentRepository.ClassGroup target = repository.lockClassGroup(classGroupId);
        EnrollmentRepository.Child child = repository.findChild(current.childId());
        ensureEligible(child, target, academicYear);
        Enrollment replacement = current.transferTo(target.id(), academicYear, LocalDate.now());
        repository.updateStatus(id, current.status());
        return repository.add(replacement);
    }

    public void cancel(long id) {
        Enrollment enrollment = repository.findEnrollmentForUpdate(id);
        enrollment.cancel();
        repository.updateStatus(id, enrollment.status());
    }

    public void complete(long id) {
        Enrollment enrollment = repository.findEnrollmentForUpdate(id);
        enrollment.complete();
        repository.updateStatus(id, enrollment.status());
    }

    private void ensureEligible(EnrollmentRepository.Child child, EnrollmentRepository.ClassGroup group, int year) {
        if (child != null && child.status() != ActiveStatus.ACTIVE) {
            throw DomainException.conflict("Crianças inativas não podem receber matrícula.");
        }
        long occupied = repository.countActive(group.id(), year);
        boolean duplicate = child != null && repository.hasActiveEnrollment(child.id(), group.id(), year);
        DomainRules.canEnroll(
                child != null,
                child != null && child.hasGuardian(),
                group.status() == ActiveStatus.ACTIVE,
                group.capacity(),
                Math.toIntExact(occupied),
                duplicate,
                year);
    }
}
