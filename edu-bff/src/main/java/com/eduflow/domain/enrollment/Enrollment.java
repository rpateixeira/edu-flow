package com.eduflow.domain.enrollment;

import com.eduflow.domain.shared.AcademicYear;
import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import java.time.LocalDate;
import java.util.Objects;

public final class Enrollment {
    private final Long id;
    private final long childId;
    private final long classGroupId;
    private final AcademicYear academicYear;
    private final LocalDate enrollmentDate;
    private EnrollmentStatus status;

    private Enrollment(
            Long id,
            long childId,
            long classGroupId,
            AcademicYear academicYear,
            LocalDate enrollmentDate,
            EnrollmentStatus status) {
        this.id = id;
        this.childId = childId;
        this.classGroupId = classGroupId;
        this.academicYear = academicYear;
        this.enrollmentDate = enrollmentDate;
        this.status = Objects.requireNonNull(status);
    }

    public static Enrollment start(long childId, long classGroupId, int academicYear, LocalDate enrollmentDate) {
        return new Enrollment(
                null,
                childId,
                classGroupId,
                new AcademicYear(academicYear),
                Objects.requireNonNull(enrollmentDate),
                EnrollmentStatus.ACTIVE);
    }

    public static Enrollment reconstitute(
            Long id,
            long childId,
            long classGroupId,
            int academicYear,
            LocalDate enrollmentDate,
            EnrollmentStatus status) {
        return new Enrollment(
                id,
                childId,
                classGroupId,
                new AcademicYear(academicYear),
                Objects.requireNonNull(enrollmentDate),
                status);
    }

    public Enrollment transferTo(long targetClassGroupId, int targetAcademicYear, LocalDate transferDate) {
        requireActive("Somente uma matrícula ativa pode ser transferida.");
        status = EnrollmentStatus.TRANSFERRED;
        return start(childId, targetClassGroupId, targetAcademicYear, transferDate);
    }

    public void cancel() {
        if (status != EnrollmentStatus.ACTIVE && status != EnrollmentStatus.PENDING) {
            throw DomainException.conflict("Somente uma matrícula ativa ou pendente pode ser cancelada.");
        }
        status = EnrollmentStatus.CANCELLED;
    }

    public void complete() {
        requireActive("Somente uma matrícula ativa pode ser concluída.");
        status = EnrollmentStatus.COMPLETED;
    }

    private void requireActive(String message) {
        if (status != EnrollmentStatus.ACTIVE) {
            throw DomainException.conflict(message);
        }
    }

    public Long id() {
        return id;
    }

    public long childId() {
        return childId;
    }

    public long classGroupId() {
        return classGroupId;
    }

    public int academicYear() {
        return academicYear.value();
    }

    public LocalDate enrollmentDate() {
        return enrollmentDate;
    }

    public EnrollmentStatus status() {
        return status;
    }
}
