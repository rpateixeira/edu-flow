package com.eduflow.domain.shared;

public record PersonName(String value) {
    public PersonName {
        if (value == null || value.isBlank()) {
            throw DomainException.badRequest("O nome precisa ser válido.");
        }
        value = value.trim();
    }

    public static PersonName of(String value, String subject) {
        if (value == null || value.isBlank()) {
            throw DomainException.badRequest(subject + " precisa ter um nome válido.");
        }
        return new PersonName(value);
    }
}
