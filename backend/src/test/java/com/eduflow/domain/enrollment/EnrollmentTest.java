package com.eduflow.domain.enrollment;

import static com.eduflow.domain.shared.Statuses.EnrollmentStatus.ACTIVE;
import static com.eduflow.domain.shared.Statuses.EnrollmentStatus.CANCELLED;
import static com.eduflow.domain.shared.Statuses.EnrollmentStatus.TRANSFERRED;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EnrollmentTest {
    @Test
    void transferMovesTheCurrentEnrollmentAndKeepsTheReplacementActive() {
        Enrollment current = Enrollment.start(1, 2, LocalDate.now().getYear(), LocalDate.now());

        Enrollment replacement = current.transferTo(3, LocalDate.now().getYear(), LocalDate.now());

        assertEquals(TRANSFERRED, current.status());
        assertEquals(3, replacement.classGroupId());
        assertEquals(ACTIVE, replacement.status());
    }

    @Test
    void cancellationChangesTheAggregateStateWithoutDeletingIt() {
        Enrollment enrollment = Enrollment.start(1, 2, LocalDate.now().getYear(), LocalDate.now());

        enrollment.cancel();

        assertEquals(CANCELLED, enrollment.status());
        assertEquals(1, enrollment.childId());
    }
}
