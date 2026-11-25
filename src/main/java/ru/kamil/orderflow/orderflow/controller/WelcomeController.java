package ru.kamil.orderflow.orderflow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.kamil.orderflow.orderflow.dto.PingResponse;
import ru.kamil.orderflow.orderflow.dto.WelcomeResponse;
import ru.kamil.orderflow.orderflow.dto.AboutResponse;
import ru.kamil.orderflow.orderflow.service.AboutService;
import ru.kamil.orderflow.orderflow.service.WelcomeService;

@RestController
@RequestMapping("/api/v1")
public class WelcomeController {

    private final WelcomeService welcomeService;


    public WelcomeController(WelcomeService welcomeService) {
        this.welcomeService = welcomeService;
    }

    @GetMapping("/welcome")
    public WelcomeResponse welcome() {
        return new WelcomeResponse("OrderFlow",
                welcomeService.getMessage());
    }

    @GetMapping("/ping")
    public PingResponse ping() {
        return new PingResponse("pong");
    }

}
