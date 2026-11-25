package ru.kamil.orderflow.orderflow.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        @NotBlank(message = "Название товара обязательно")

        @Size(max = 150, message = "Название не должно превышать 150 символов")

        String name,

        String description,

        @NotNull(message = "Цена обязательна")
        @DecimalMin(
                value = "0.01",
                message = "Цена должна быть больше нуля"
        )
        @Digits(
                integer = 10,
                fraction = 2,
                message = "Цена должна содержать не более 10 целых и 2 дробных цифр"
        )
        BigDecimal price,

        @NotNull(message = "Количество обязательно")
        @PositiveOrZero(
                message = "Количество не может быть отрицательным"
        )
        Integer stockQuantity) {
}
