package com.eduflow.domain.attendance;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository {
    record Group(long id, ActiveStatus status) {
    }

    record Child(long id, ActiveStatus status) {
    }

    record Record(long id, long childId, String childName, AttendanceStatus status, String observation) {
    }

    record Session(long id, long groupId, String groupName, LocalDate date, SessionStatus status, List<Record> records) {
    }

    Group lockGroup(long id);

    boolean sessionExists(long groupId, LocalDate date);

    long addSession(long groupId, LocalDate date, SessionStatus status);

    List<Session> sessions();

    List<Session> sessionsOn(LocalDate date);

    Session session(long id, boolean forUpdate);

    Child child(long id);

    boolean hasActiveEnrollment(long childId, long groupId, LocalDate date);

    void saveRecord(long sessionId, long childId, AttendanceStatus status, String observation);

    void setSessionStatus(long id, SessionStatus status);
}
