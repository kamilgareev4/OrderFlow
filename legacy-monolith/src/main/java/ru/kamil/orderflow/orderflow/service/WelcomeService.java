package ru.kamil.orderflow.orderflow.service;

import org.springframework.stereotype.Service;

@Service
public class WelcomeService {
    public String getMessage() {
        return "Application is running!";
    }
}
