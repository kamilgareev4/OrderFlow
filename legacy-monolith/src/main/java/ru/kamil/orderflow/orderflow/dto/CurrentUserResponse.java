package ru.kamil.orderflow.orderflow.dto;

import java.util.List;

public record CurrentUserResponse(
        String username,
        List<String> authorities
) {
}
