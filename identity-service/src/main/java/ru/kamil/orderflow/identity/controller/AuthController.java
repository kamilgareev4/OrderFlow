
package ru.kamil.orderflow.identity.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import ru.kamil.orderflow.identity.dto.LoginRequest;
import ru.kamil.orderflow.identity.dto.TokenResponse;
import ru.kamil.orderflow.identity.service.AuthenticationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        TokenResponse response = authenticationService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Map<String, Object> response = Map.of(
                "username", jwt.getSubject(),
                "roles", jwt.getClaimAsStringList("roles")
        );

        return ResponseEntity.ok(response);
    }
}
