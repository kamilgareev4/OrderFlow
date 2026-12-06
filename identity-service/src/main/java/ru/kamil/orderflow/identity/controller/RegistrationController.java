package ru.kamil.orderflow.identity.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ru.kamil.orderflow.identity.dto.UserRegistrationRequest;
import ru.kamil.orderflow.identity.dto.UserRegistrationResponse;
import ru.kamil.orderflow.identity.service.UserService;

@RestController
@RequestMapping("/api/v1/auth")
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserRegistrationResponse> register(
            @Valid @RequestBody UserRegistrationRequest request
    ) {
        UserRegistrationResponse response = userService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
