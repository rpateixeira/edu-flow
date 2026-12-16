package com.eduflow.infra.dailyrecord.persistence;

import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.school.persistence.StaffMemberEntity;
import com.eduflow.infra.shared.persistence.BaseEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "child_daily_notes")
public class ChildDailyNoteEntity extends BaseEntity {
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    public ChildEntity child;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "class_group_id", nullable = false)
    public ClassGroupEntity classGroup;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "staff_member_id", nullable = false)
    public StaffMemberEntity staffMember;

    @NotNull
    @Column(nullable = false)
    public LocalDate recordDate;

    @NotBlank
    @Column(nullable = false, length = 500)
    public String description;
}
