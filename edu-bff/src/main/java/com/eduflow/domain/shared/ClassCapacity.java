package com.eduflow.domain.shared;

public record ClassCapacity(int value) {
    public ClassCapacity {
        if (value < 1) {
            throw DomainException.badRequest("A capacidade deve ser maior que zero.");
        }
    }

    public long available(long occupied) {
        return Math.max(0, value - occupied);
    }
}
