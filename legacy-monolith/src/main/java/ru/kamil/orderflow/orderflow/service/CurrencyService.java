package ru.kamil.orderflow.orderflow.service;

import org.springframework.stereotype.Service;
import ru.kamil.orderflow.orderflow.config.CurrencySettings;

@Service
public class CurrencyService {

    private final CurrencySettings currencySettings;

    public CurrencyService(CurrencySettings currencySettings) {
        this.currencySettings = currencySettings;
    }

    public String getCurrency(){
        return currencySettings.currency();
    }
}
