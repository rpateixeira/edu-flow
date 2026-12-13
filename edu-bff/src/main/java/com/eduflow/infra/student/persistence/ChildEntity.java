package com.eduflow.infra.student.persistence;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "children")
public class ChildEntity extends BaseEntity {
    @NotBlank
    @Column(nullable = false)
    public String fullName;

    @NotNull
    @PastOrPresent
    @Column(nullable = false)
    public LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public ActiveStatus status = ActiveStatus.ACTIVE;

    @ManyToMany
    @JoinTable(
            name = "child_guardians",
            joinColumns = @JoinColumn(name = "child_id"),
            inverseJoinColumns = @JoinColumn(name = "guardian_id"))
    public Set<GuardianEntity> guardians = new HashSet<>();
}
