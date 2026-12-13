package com.eduflow.infra.student.persistence;

import com.eduflow.infra.shared.persistence.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "guardians")
public class GuardianEntity extends BaseEntity {
    @NotBlank
    public String fullName;

    @NotBlank
    public String relationship;

    @NotBlank
    public String phone;

    @Email
    public String email;
}
