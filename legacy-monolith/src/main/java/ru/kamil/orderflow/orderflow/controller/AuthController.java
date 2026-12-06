
package ru.kamil.orderflow.orderflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import ru.kamil.orderflow.orderflow.dto.*;
import ru.kamil.orderflow.orderflow.service.AuthenticationService;
import ru.kamil.orderflow.orderflow.service.UserService;

import java.util.List;

@Tag(
        name = "Authentication",
        description = "API для регистрации и авторизации пользователей"
)
@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    public AuthController(UserService userService,AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    @Operation(
            summary = "Зарегистрировать пользователя",
            description = "Создаёт новый пользовательский аккаунт"
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно зарегистрирован"
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации входных данных"
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Пользователь с таким логином уже существует"
            )

    })
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserRegistrationResponse register(
            @Valid @RequestBody UserRegistrationRequest request
    ) {
        return userService.register(request);
    }

    @GetMapping("/auth/me")
    public CurrentUserResponse getCurrentUser(
            Authentication authentication
    ) {

        // Получаем права текущего пользователя
        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Формируем DTO ответа
        return new CurrentUserResponse(
                authentication.getName(),
                authorities
        );
    }

    @PostMapping("/auth/login")
    public TokenResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authenticationService.login(request);
    }
}
