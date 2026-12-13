package com.eduflow.domain.attendance;

import com.eduflow.domain.shared.DomainRules;
import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import java.time.LocalDate;
import java.util.Objects;

public final class AttendanceSession {
    private final long classGroupId;
    private final LocalDate attendanceDate;
    private SessionStatus status;

    private AttendanceSession(long classGroupId, LocalDate attendanceDate, SessionStatus status) {
        this.classGroupId = classGroupId;
        this.attendanceDate = Objects.requireNonNull(attendanceDate);
        this.status = Objects.requireNonNull(status);
    }

    public static AttendanceSession open(long classGroupId, LocalDate attendanceDate) {
        DomainRules.attendanceAllowed(true, true, attendanceDate);
        return new AttendanceSession(classGroupId, attendanceDate, SessionStatus.OPEN);
    }

    public static AttendanceSession reconstitute(
            long classGroupId,
            LocalDate attendanceDate,
            SessionStatus status) {
        return new AttendanceSession(classGroupId, attendanceDate, status);
    }

    public void ensureCanRecord(boolean hasActiveEnrollment) {
        DomainRules.attendanceAllowed(
                status == SessionStatus.OPEN,
                hasActiveEnrollment,
                attendanceDate);
    }

    public void close() {
        if (status != SessionStatus.OPEN) {
            throw DomainException.conflict("Sessões encerradas não podem ser modificadas.");
        }
        status = SessionStatus.CLOSED;
    }

    public SessionStatus status() {
        return status;
    }
}
