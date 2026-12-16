package com.eduflow.infra.school.persistence;

import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "classrooms")
public class ClassroomEntity extends BaseEntity {
    @NotBlank
    @Column(nullable = false)
    public String name;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    public Integer capacity;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "school_unit_id", nullable = false)
    public SchoolUnitEntity schoolUnit;
}
