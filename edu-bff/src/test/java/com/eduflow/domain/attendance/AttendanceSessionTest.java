package com.eduflow.domain.attendance;

import static com.eduflow.domain.shared.Statuses.SessionStatus.CLOSED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.eduflow.domain.shared.DomainException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AttendanceSessionTest {
    @Test
    void closedSessionRejectsFurtherAttendance() {
        AttendanceSession session = AttendanceSession.open(1, LocalDate.now());
        session.close();

        assertEquals(CLOSED, session.status());
        assertThrows(DomainException.class, () -> session.ensureCanRecord(true));
    }
}
