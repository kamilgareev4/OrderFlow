package ru.kamil.orderflow.orderflow.dto;

import ru.kamil.orderflow.orderflow.entity.UserRole;

import java.time.Instant;

public record UserRegistrationResponse(
        Long id,
        String username,
        UserRole role,
        Instant createdAt
) {
}
