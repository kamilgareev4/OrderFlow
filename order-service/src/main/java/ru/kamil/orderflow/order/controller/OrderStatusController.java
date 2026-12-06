package ru.kamil.orderflow.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderStatusController {

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of(
                "service", "order-service",
                "status", "UP"
        );
    }
}