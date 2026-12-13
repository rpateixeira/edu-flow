package com.eduflow.domain.shared;

import java.time.LocalDate;

public final class DomainRules {
    private DomainRules() {
    }

    public static String validName(String name, String subject) {
        return PersonName.of(name, subject).value();
    }

    public static void birthDateNotInFuture(LocalDate birthDate) {
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
            throw DomainException.badRequest("A data de nascimento não pode ser futura.");
        }
    }

    public static void positiveCapacity(int capacity) {
        new ClassCapacity(capacity);
    }

    public static void canEnroll(
            boolean childExists,
            boolean hasGuardian,
            boolean classActive,
            int capacity,
            int occupied,
            boolean duplicate,
            int academicYear) {
        if (!childExists) {
            throw DomainException.notFound("Criança não encontrada.");
        }
        if (!hasGuardian) {
            throw DomainException.conflict("A criança precisa possuir pelo menos um responsável antes da matrícula.");
        }
        if (!new AcademicYear(academicYear).isOpen()) {
            throw DomainException.conflict("O período letivo informado já foi encerrado.");
        }
        if (!classActive) {
            throw DomainException.conflict("A turma está inativa e não recebe matrículas.");
        }
        positiveCapacity(capacity);
        if (duplicate) {
            throw DomainException.conflict("Já existe matrícula ativa desta criança nesta turma e período.");
        }
        if (occupied >= capacity) {
            throw DomainException.conflict("A turma atingiu sua capacidade máxima.");
        }
    }

    public static void attendanceAllowed(boolean sessionOpen, boolean hasActiveEnrollment, LocalDate attendanceDate) {
        if (!sessionOpen) {
            throw DomainException.conflict("A sessão de frequência está encerrada.");
        }
        if (attendanceDate == null || attendanceDate.isAfter(LocalDate.now())) {
            throw DomainException.badRequest("Não é permitido registrar frequência em uma data futura.");
        }
        if (!hasActiveEnrollment) {
            throw DomainException.conflict("A criança não possui matrícula ativa nesta turma na data informada.");
        }
    }

    public static void canAssignStaff(boolean staffActive) {
        if (!staffActive) {
            throw DomainException.conflict("Profissionais inativos não podem ser alocados.");
        }
    }

    public static void canActivateClass(boolean hasResponsibleStaff) {
        if (!hasResponsibleStaff) {
            throw DomainException.conflict("A turma precisa de pelo menos um profissional responsável para ser ativada.");
        }
    }

    public static void briefObservation(String description) {
        if (description == null || description.isBlank()) {
            throw DomainException.badRequest("A observação individual é obrigatória.");
        }
        if (description.length() > 500) {
            throw DomainException.badRequest("A observação individual deve ter no máximo 500 caracteres.");
        }
    }
}
