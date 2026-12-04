
package ru.kamil.orderflow.orderflow.controller;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ru.kamil.orderflow.orderflow.dto.UserRegistrationRequest;
import ru.kamil.orderflow.orderflow.dto.UserRegistrationResponse;
import ru.kamil.orderflow.orderflow.service.UserService;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    private static final String PASSWORD = "SecurePass123";

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine")
                    .withDatabaseName("orderflow_test")
                    .withUsername("orderflow_test")
                    .withPassword("orderflow_test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add(
                "JWT_SECRET",
                () -> Base64.getEncoder().encodeToString(
                        "orderflow-test-secret-key-32bytes!!"
                                .getBytes(StandardCharsets.UTF_8)
                )
        );
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // 1. Успешная авторизация и получение информации о пользователе

    @Test
    void shouldAuthenticateUserWithCorrectCredentials() throws Exception {

        String username = "jwt_auth_user";
        String password = PASSWORD;

        UserRegistrationResponse registeredUser =
                userService.register(
                        new UserRegistrationRequest(username, password)
                );

        assertNotNull(registeredUser.id());

        // Проверяем, что пароль хранится в виде хеша
        assertTrue(
                passwordEncoder.matches(
                        password,
                        userService.findByUsername(username)
                                .orElseThrow()
                                .getPasswordHash()
                )
        );

        // Получаем JWT через endpoint авторизации
        String token = login(username, password);

        // Используем JWT для получения текущего пользователя
        mockMvc.perform(
                        get("/api/v1/auth/me")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.authorities", hasItem("ROLE_USER")));
    }


    // 2. Неправильный пароль

    @Test
    void shouldReturn401WhenPasswordIsIncorrect() throws Exception {

        String username = "wrong_password_user";

        userService.register(
                new UserRegistrationRequest(username, PASSWORD)
        );

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "username": "wrong_password_user",
                                            "password": "WrongPassword123"
                                        }
                                        """)
                )
                .andExpect(status().isUnauthorized());
    }


    // 3. Запрос без JWT

    @Test
    void shouldReturn401WhenTokenIsMissing() throws Exception {

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }


    // Получаем JWT через POST /api/v1/auth/login

    private String login(String username, String password) throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "username": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(username, password))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        return (String) JsonPath.read(responseBody, "$.accessToken");
    }
}
