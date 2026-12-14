package com.eduflow.domain.shared;

import static com.eduflow.domain.shared.DomainException.Kind.BAD_REQUEST;
import static com.eduflow.domain.shared.DomainException.Kind.CONFLICT;
import static com.eduflow.domain.shared.DomainException.Kind.NOT_FOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DomainRulesTest {
    @Test
    void childWithoutGuardianCannotBeEnrolled() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> DomainRules.canEnroll(true, false, true, 10, 0, false, LocalDate.now().getYear()));
        assertEquals(CONFLICT, exception.kind());
    }

    @Test
    void missingChildReturnsNotFound() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> DomainRules.canEnroll(false, false, true, 10, 0, false, LocalDate.now().getYear()));
        assertEquals(NOT_FOUND, exception.kind());
    }

    @Test
    void zeroCapacityIsRejected() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> DomainRules.positiveCapacity(0));
        assertEquals(BAD_REQUEST, exception.kind());
    }

    @Test
    void fullClassRejectsEnrollment() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> DomainRules.canEnroll(true, true, true, 1, 1, false, LocalDate.now().getYear()));
        assertEquals(CONFLICT, exception.kind());
    }

    @Test
    void duplicateActiveEnrollmentIsRejected() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> DomainRules.canEnroll(true, true, true, 10, 1, true, LocalDate.now().getYear()));
        assertEquals(CONFLICT, exception.kind());
    }

    @Test
    void closedSessionAndMissingEnrollmentCannotBeRecorded() {
        DomainException closed = assertThrows(
                DomainException.class,
                () -> DomainRules.attendanceAllowed(false, true, LocalDate.now()));
        DomainException noEnrollment = assertThrows(
                DomainException.class,
                () -> DomainRules.attendanceAllowed(true, false, LocalDate.now()));

        assertEquals(CONFLICT, closed.kind());
        assertEquals(CONFLICT, noEnrollment.kind());
    }

    @Test
    void futureAttendanceDateIsRejected() {
        DomainException exception = assertThrows(
                DomainException.class,
                () -> DomainRules.attendanceAllowed(true, true, LocalDate.now().plusDays(1)));
        assertEquals(BAD_REQUEST, exception.kind());
    }

    @Test
    void inactiveStaffAndClassWithoutResponsibleCannotBeActivated() {
        DomainException inactiveStaff = assertThrows(
                DomainException.class,
                () -> DomainRules.canAssignStaff(false));
        DomainException noResponsible = assertThrows(
                DomainException.class,
                () -> DomainRules.canActivateClass(false));

        assertEquals(CONFLICT, inactiveStaff.kind());
        assertEquals(CONFLICT, noResponsible.kind());
    }

    @Test
    void individualNotesAreBriefAndRequired() {
        DomainException missing = assertThrows(
                DomainException.class,
                () -> DomainRules.briefObservation(" "));
        DomainException tooLong = assertThrows(
                DomainException.class,
                () -> DomainRules.briefObservation("x".repeat(501)));

        assertEquals(BAD_REQUEST, missing.kind());
        assertEquals(BAD_REQUEST, tooLong.kind());
    }

    @Test
    void valueObjectsNormalizeNamesAndCalculateCapacity() {
        assertEquals("Ana Silva", PersonName.of(" Ana Silva ", "A criança").value());
        assertEquals(2, new ClassCapacity(5).available(3));
        assertEquals(0, new ClassCapacity(5).available(8));
    }
}
