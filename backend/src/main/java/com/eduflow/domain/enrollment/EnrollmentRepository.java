package com.eduflow.domain.enrollment;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import java.time.LocalDate;
import java.util.List;

public interface EnrollmentRepository {
    record Child(long id, ActiveStatus status, boolean hasGuardian) {
    }

    record ClassGroup(long id, ActiveStatus status, int capacity) {
    }

    record EnrollmentDetails(
            Long id, Long childId, String childName, Long classGroupId, String classGroupName,
            Integer academicYear, LocalDate enrollmentDate, EnrollmentStatus status) {
    }

    List<EnrollmentDetails> findAll();

    EnrollmentDetails findById(long id);

    Child findChild(long id);

    ClassGroup lockClassGroup(long id);

    Enrollment findEnrollmentForUpdate(long id);

    long countActive(long classGroupId, int academicYear);

    long countByStatus(EnrollmentStatus status);

    boolean hasActiveEnrollment(long childId, long classGroupId, int academicYear);

    long add(Enrollment enrollment);

    void updateStatus(long enrollmentId, EnrollmentStatus status);
}
