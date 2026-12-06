package ru.kamil.orderflow.orderflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "orderflow")
public record OrderFlowProperties(String name,
                                  String description,
                                  String version) {
}
