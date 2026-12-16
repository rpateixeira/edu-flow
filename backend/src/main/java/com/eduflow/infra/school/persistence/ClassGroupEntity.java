package com.eduflow.infra.school.persistence;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "class_groups")
public class ClassGroupEntity extends BaseEntity {
    @NotBlank
    @Column(nullable = false)
    public String name;

    @NotBlank
    @Column(nullable = false)
    public String educationalStage;

    @NotNull
    @Column(nullable = false)
    public Integer academicYear;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    public Integer capacity;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    public ClassroomEntity classroom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public ActiveStatus status = ActiveStatus.INACTIVE;

    @Version
    public long version;
}
