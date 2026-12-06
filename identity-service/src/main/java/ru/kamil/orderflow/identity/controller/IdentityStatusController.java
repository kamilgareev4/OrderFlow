package ru.kamil.orderflow.identity.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/identity")
public class IdentityStatusController {

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of(
                "service", "identity-service",
                "status", "UP"
        );
    }
}