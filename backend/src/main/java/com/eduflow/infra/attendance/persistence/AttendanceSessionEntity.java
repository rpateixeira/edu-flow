package com.eduflow.infra.attendance.persistence;

import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(
        name = "attendance_sessions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"class_group_id", "attendance_date"}))
public class AttendanceSessionEntity extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "class_group_id", nullable = false)
    public ClassGroupEntity classGroup;

    @NotNull
    @Column(name = "attendance_date", nullable = false)
    public LocalDate attendanceDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public SessionStatus status = SessionStatus.OPEN;
}
