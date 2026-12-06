
package ru.kamil.orderflow.orderflow.controller;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.kamil.orderflow.orderflow.dto.UserRegistrationRequest;
import ru.kamil.orderflow.orderflow.dto.UserRegistrationResponse;
import ru.kamil.orderflow.orderflow.entity.UserRole;
import ru.kamil.orderflow.orderflow.exception.GlobalExceptionHandler;
import ru.kamil.orderflow.orderflow.exception.UsernameAlreadyExistsException;
import ru.kamil.orderflow.orderflow.exception.PasswordTooLongException;
import ru.kamil.orderflow.orderflow.service.AuthenticationService;
import ru.kamil.orderflow.orderflow.service.UserService;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthenticationService authenticationService;


    // 1. Успешная регистрация пользователя

    @Test
    void shouldRegisterUser() throws Exception {

        // Arrange

        UserRegistrationResponse response = new UserRegistrationResponse(
                1L,
                "kamil_api_test",
                UserRole.USER,
                Instant.parse("2026-11-27T10:00:00Z")
        );

        when(userService.register(any(UserRegistrationRequest.class)))
                .thenReturn(response);

        String json = """
                {
                    "username": "kamil_api_test",
                    "password": "SecurePass123"
                }
                """;

        // Act & Assert

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("kamil_api_test"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // Verify

        verify(userService).register(any(UserRegistrationRequest.class));
    }


    // 2. Проверка валидации входящих данных

    @Test
    void shouldReturn400WhenRegistrationDataIsInvalid() throws Exception {

        // Arrange

        String json = """
                {
                    "username": "ka",
                    "password": "123"
                }
                """;

        // Act & Assert

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        // Сервис не должен вызываться,
        // поскольку Bean Validation остановила запрос.

        verifyNoInteractions(userService);
    }


    // 3. Проверка регистрации с уже существующим username

    @Test
    void shouldReturn409WhenUsernameAlreadyExists() throws Exception {

        // Arrange

        String username = "kamil_api_test";

        String json = """
                {
                    "username": "kamil_api_test",
                    "password": "SecurePass123"
                }
                """;

        when(userService.register(any(UserRegistrationRequest.class)))
                .thenThrow(new UsernameAlreadyExistsException(username));

        // Act & Assert

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error")
                        .value("Username '" + username + "' is already taken"));

        // Verify

        verify(userService).register(any(UserRegistrationRequest.class));
    }


    // 4. Проверка ограничения длины пароля BCrypt

    @Test
    void shouldReturn400WhenPasswordExceedsBcryptLimit() throws Exception {

        // Arrange

        String longPassword = "a".repeat(73);

        String json = """
                {
                    "username": "new_user",
                    "password": "%s"
                }
                """.formatted(longPassword);

        when(userService.register(any(UserRegistrationRequest.class)))
                .thenThrow(new PasswordTooLongException(
                        "Password must not exceed 72 bytes in UTF-8"
                ));

        // Act & Assert

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        // Verify

        verify(userService).register(any(UserRegistrationRequest.class));
    }
}
