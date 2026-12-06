package ru.kamil.orderflow.orderflow.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "OrderFlow API",
                version = "1.0",
                description = """
                        REST API для управления интернет-магазином OrderFlow.

                        API предоставляет возможности для создания,
                        получения, обновления и удаления товаров.
                        Поддерживает пагинацию, сортировку
                        и обработку ошибок.
                        """
        )
)
public class OpenApiConfig {
}