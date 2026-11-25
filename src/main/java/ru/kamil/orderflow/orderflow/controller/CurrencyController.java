package ru.kamil.orderflow.orderflow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.kamil.orderflow.orderflow.config.CurrencySettings;
import ru.kamil.orderflow.orderflow.service.CurrencyService;

@RestController
@RequestMapping("/api/v1")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/currency")
    public CurrencySettings getCurrency(){
        return new CurrencySettings(currencyService.getCurrency());
    }
}
