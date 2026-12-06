package ru.kamil.orderflow.catalog.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogStatusController {

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of(
                "service", "catalog-service",
                "status", "UP"
        );
    }
}