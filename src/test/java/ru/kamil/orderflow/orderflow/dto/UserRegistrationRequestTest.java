
package ru.kamil.orderflow.orderflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UserRegistrationRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {

        // Создаём фабрику Bean Validation
        validatorFactory = Validation.buildDefaultValidatorFactory();

        // Получаем объект, который будет проверять DTO
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {

        // Освобождаем ресурсы фабрики после завершения тестов
        validatorFactory.close();
    }

    @Test
    void shouldPassValidationWhenRegistrationDataIsValid() {

        // Arrange — создаём корректные регистрационные данные
        UserRegistrationRequest request = new UserRegistrationRequest(
                "kamil",
                "secure-password-123"
        );

        // Act — запускаем Bean Validation
        Set<ConstraintViolation<UserRegistrationRequest>> violations =
                validator.validate(request);

        // Assert — ошибок валидации быть не должно
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectUsernameWhenItIsTooShort() {

        // Arrange — логин содержит только 2 символа
        UserRegistrationRequest request = new UserRegistrationRequest(
                "ka",
                "secure-password-123"
        );

        // Act — проверяем DTO
        Set<ConstraintViolation<UserRegistrationRequest>> violations =
                validator.validate(request);

        // Assert — должна обнаружиться одна ошибка
        assertEquals(1, violations.size());

        // Проверяем, что ошибка относится именно к username
        assertEquals(
                "username",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectPasswordWhenItIsTooShort() {

        // Arrange — пароль содержит только 7 символов
        UserRegistrationRequest request = new UserRegistrationRequest(
                "kamil",
                "1234567"
        );

        // Act — проверяем DTO
        Set<ConstraintViolation<UserRegistrationRequest>> violations =
                validator.validate(request);

        // Assert — должна обнаружиться одна ошибка
        assertEquals(1, violations.size());

        // Проверяем, что ошибка относится именно к password
        assertEquals(
                "password",
                violations.iterator().next().getPropertyPath().toString()
        );
    }

    @Test
    void shouldRejectBlankRegistrationFields() {

        // Arrange — передаём пустые строки
        UserRegistrationRequest request = new UserRegistrationRequest(
                "",
                ""
        );

        // Act — запускаем проверку
        Set<ConstraintViolation<UserRegistrationRequest>> violations =
                validator.validate(request);

        // Assert — проверяем, что оба поля не прошли валидацию
        Set<String> invalidFields = violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of("username", "password"), invalidFields);
    }
}
