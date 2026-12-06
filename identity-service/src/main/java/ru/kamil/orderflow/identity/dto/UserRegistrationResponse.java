package ru.kamil.orderflow.identity.dto;

import ru.kamil.orderflow.identity.entity.UserRole;

import java.time.Instant;

public record UserRegistrationResponse(
        Long id,
        String username,
        UserRole role,
        Instant createdAt
) {
}
