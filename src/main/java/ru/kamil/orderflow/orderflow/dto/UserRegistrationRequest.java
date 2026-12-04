package ru.kamil.orderflow.orderflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(

        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 100,
                message = "Логин должен содержать от 3 до 100 символов")
        String username,

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, max = 128,
                message = "Пароль должен содержать от 8 до 128 символов")
        String password

) {
}
