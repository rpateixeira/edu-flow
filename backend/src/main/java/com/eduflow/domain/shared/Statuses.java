package com.eduflow.domain.shared;

public final class Statuses {
    private Statuses() {
    }

    public enum ActiveStatus {
        ACTIVE,
        INACTIVE
    }

    public enum EnrollmentStatus {
        PENDING,
        ACTIVE,
        TRANSFERRED,
        CANCELLED,
        COMPLETED
    }

    public enum AttendanceStatus {
        PRESENT,
        ABSENT,
        JUSTIFIED_ABSENCE,
        LATE
    }

    public enum SessionStatus {
        OPEN,
        CLOSED
    }
}
