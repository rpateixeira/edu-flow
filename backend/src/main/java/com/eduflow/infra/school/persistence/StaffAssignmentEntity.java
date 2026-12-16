package com.eduflow.infra.school.persistence;

import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(
        name = "staff_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"staff_member_id", "class_group_id"}))
public class StaffAssignmentEntity extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "staff_member_id", nullable = false)
    public StaffMemberEntity staffMember;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "class_group_id", nullable = false)
    public ClassGroupEntity classGroup;

    @NotBlank
    @Column(nullable = false)
    public String assignmentRole;
}
