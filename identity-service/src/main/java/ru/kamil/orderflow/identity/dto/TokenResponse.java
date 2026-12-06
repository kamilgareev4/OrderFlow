package ru.kamil.orderflow.identity.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
