package ru.kamil.orderflow.orderflow.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
