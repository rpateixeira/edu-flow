package com.eduflow.infra.school.persistence;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "school_units")
public class SchoolUnitEntity extends BaseEntity {
    @NotBlank
    @Column(nullable = false)
    public String name;

    public String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public ActiveStatus status = ActiveStatus.ACTIVE;
}
