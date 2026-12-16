package com.eduflow.infra.attendance.persistence;

import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.infra.shared.persistence.BaseEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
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

@Entity
@Table(
        name = "attendance_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"attendance_session_id", "child_id"}))
public class AttendanceRecordEntity extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "attendance_session_id", nullable = false)
    public AttendanceSessionEntity attendanceSession;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    public ChildEntity child;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false)
    public AttendanceStatus attendanceStatus;

    @Column(length = 500)
    public String observation;
}
