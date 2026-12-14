package com.eduflow.domain.attendance;

import static com.eduflow.domain.shared.Statuses.AttendanceStatus.ABSENT;
import static com.eduflow.domain.shared.Statuses.AttendanceStatus.LATE;
import static com.eduflow.domain.shared.Statuses.AttendanceStatus.PRESENT;
import static com.eduflow.domain.shared.Statuses.SessionStatus.CLOSED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class AttendanceServiceTest {
    private final LocalDate today = LocalDate.now();
    private final FakeRepository repository = new FakeRepository();
    private final AttendanceService service = new AttendanceService(repository);

    @Test
    void closedSessionRejectsNewRecords() {
        repository.session = new AttendanceRepository.Session(1, 2, "Turma", today, CLOSED, List.of());

        assertThrows(DomainException.class,
                () -> service.saveRecords(1, List.of(new AttendanceService.RecordInput(3, PRESENT, null))));
        assertEquals(0, repository.writes);
    }

    @Test
    void summaryCountsLateAsAttendance() {
        repository.session = new AttendanceRepository.Session(1, 2, "Turma", today, CLOSED, List.of(
                new AttendanceRepository.Record(1, 3, "A", PRESENT, null),
                new AttendanceRepository.Record(2, 4, "B", LATE, null),
                new AttendanceRepository.Record(3, 5, "C", ABSENT, null)));

        AttendanceService.Summary summary = service.summary(today);

        assertEquals(1, summary.sessions());
        assertEquals(1, summary.present());
        assertEquals(1, summary.absent());
        assertEquals(1, summary.late());
        assertEquals(67, summary.rate());
    }

    private static class FakeRepository implements AttendanceRepository {
        Session session;
        int writes;

        @Override public Group lockGroup(long id) { throw new UnsupportedOperationException(); }
        @Override public boolean sessionExists(long groupId, LocalDate date) { throw new UnsupportedOperationException(); }
        @Override public long addSession(long groupId, LocalDate date, SessionStatus status) { throw new UnsupportedOperationException(); }
        @Override public List<Session> sessions() { throw new UnsupportedOperationException(); }
        @Override public List<Session> sessionsOn(LocalDate date) { return List.of(session); }
        @Override public Session session(long id, boolean forUpdate) { return session; }
        @Override public Child child(long id) { throw new UnsupportedOperationException(); }
        @Override public boolean hasActiveEnrollment(long childId, long groupId, LocalDate date) { throw new UnsupportedOperationException(); }
        @Override public void saveRecord(long sessionId, long childId, AttendanceStatus status, String observation) { writes++; }
        @Override public void setSessionStatus(long id, SessionStatus status) { throw new UnsupportedOperationException(); }
    }
}
