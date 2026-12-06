package ru.kamil.orderflow.orderflow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.kamil.orderflow.orderflow.dto.AboutResponse;
import ru.kamil.orderflow.orderflow.service.AboutService;

@RestController
@RequestMapping("/api/v1")
public class AboutController {

    private final AboutService aboutService;

    public AboutController(AboutService aboutService) {
        this.aboutService = aboutService;
    }

    @GetMapping("/about")
    public AboutResponse about(){
        return aboutService.getAbout();
    }
}
