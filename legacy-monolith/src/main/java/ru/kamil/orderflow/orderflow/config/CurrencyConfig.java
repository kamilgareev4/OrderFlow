package ru.kamil.orderflow.orderflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CurrencyConfig {

    @Bean
    public CurrencySettings getCurrencySettings(){
        return new CurrencySettings("RUB");
    }
}
