package com.eduflow.domain.student;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.DomainRules;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static com.eduflow.domain.student.StudentRepository.*;

public final class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public Child register(String name, LocalDate birthDate, ActiveStatus status) {
        String validName = DomainRules.validName(name, "A criança");
        DomainRules.birthDateNotInFuture(birthDate);
        long id = repository.addChild(validName, birthDate, status == null ? ActiveStatus.ACTIVE : status);
        return child(id);
    }

    public Child update(long id, String name, LocalDate birthDate, ActiveStatus status) {
        Child current = child(id);
        String validName = DomainRules.validName(name, "A criança");
        DomainRules.birthDateNotInFuture(birthDate);
        repository.updateChild(id, validName, birthDate, status == null ? current.status() : status);
        return child(id);
    }

    public List<Child> children() {
        return repository.children();
    }

    public Child child(long id) {
        Child child = repository.child(id);
        if (child == null) {
            throw DomainException.notFound("Criança não encontrada.");
        }
        return child;
    }

    public Child linkGuardian(long childId, long guardianId) {
        child(childId);
        guardian(guardianId);
        if (!repository.linkGuardian(childId, guardianId)) {
            throw DomainException.conflict("Este responsável já está vinculado à criança.");
        }
        return child(childId);
    }

    public Child replaceGuardian(long childId, long guardianId) {
        child(childId);
        guardian(guardianId);
        repository.replaceGuardian(childId, guardianId);
        return child(childId);
    }

    public Guardian createGuardian(String name, String relationship, String phone, String email) {
        String validName = DomainRules.validName(name, "O responsável");
        long id = repository.addGuardian(validName, relationship.trim(), phone.trim(),
                email == null ? null : email.trim());
        return guardian(id);
    }

    public Guardian updateGuardian(long id, String name, String relationship, String phone, String email) {
        guardian(id);
        String validName = DomainRules.validName(name, "O responsável");
        repository.updateGuardian(id, validName, relationship.trim(), phone.trim(),
                email == null ? null : email.trim());
        return guardian(id);
    }

    public List<GuardianSummary> guardians() {
        return repository.guardians();
    }

    public Guardian guardian(long id) {
        Guardian guardian = repository.guardian(id);
        if (guardian == null) {
            throw DomainException.notFound("Responsável não encontrado.");
        }
        return guardian;
    }
}
