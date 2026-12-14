package com.eduflow.domain.shared;

import java.time.Year;

public record AcademicYear(int value) {
    public AcademicYear {
        if (value < 2000) {
            throw DomainException.badRequest("O período letivo informado é inválido.");
        }
    }

    public boolean isOpen() {
        return value >= Year.now().getValue();
    }
}
