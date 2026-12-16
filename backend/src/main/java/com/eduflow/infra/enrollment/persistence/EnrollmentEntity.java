package com.eduflow.infra.enrollment.persistence;

import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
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
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "enrollments")
public class EnrollmentEntity extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    public ChildEntity child;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "class_group_id", nullable = false)
    public ClassGroupEntity classGroup;

    @NotNull
    @Column(nullable = false)
    public Integer academicYear;

    @NotNull
    @Column(nullable = false)
    public LocalDate enrollmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public EnrollmentStatus status = EnrollmentStatus.PENDING;
}
