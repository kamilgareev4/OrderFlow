
package ru.kamil.orderflow.orderflow;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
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

import ru.kamil.orderflow.orderflow.entity.User;
import ru.kamil.orderflow.orderflow.entity.UserRole;
import ru.kamil.orderflow.orderflow.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class JwtAuthorizationIntegrationTest {

    private static final String PASSWORD = "StrongPassword123";

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);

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
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {

        userRepository.deleteAll();

        userRepository.save(
                new User(
                        "jwt-user",
                        passwordEncoder.encode(PASSWORD),
                        UserRole.USER
                )
        );

        userRepository.save(
                new User(
                        "jwt-admin",
                        passwordEncoder.encode(PASSWORD),
                        UserRole.ADMIN
                )
        );
    }

    @Test
    void shouldAuthenticateUserWithJwt() throws Exception {

        String token = login("jwt-user");

        mockMvc.perform(
                        get("/api/v1/auth/me")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jwt-user"))
                .andExpect(jsonPath("$.authorities").value(hasItem("ROLE_USER")));
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {

        mockMvc.perform(
                        get("/api/v1/auth/me")
                                .header("Authorization", "Bearer invalid-token")
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldForbidUserFromCreatingProduct() throws Exception {

        String token = login("jwt-user");

        mockMvc.perform(
                        post("/api/v1/products")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(productJson())
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToCreateProduct() throws Exception {

        String token = login("jwt-admin");

        mockMvc.perform(
                        post("/api/v1/products")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(productJson())
                )
                .andExpect(status().isCreated());
    }

    private String login(String username) throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "username": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(username, PASSWORD))
                )
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        return (String) JsonPath.read(responseBody, "$.accessToken");
    }

    private String productJson() {

        return """
                {
                    "name": "JWT Integration Product",
                    "description": "Integration test",
                    "price": 100.00,
                    "stockQuantity": 10
                }
                """;
    }
}
