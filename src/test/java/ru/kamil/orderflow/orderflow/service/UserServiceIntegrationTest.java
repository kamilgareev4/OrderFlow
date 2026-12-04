
package ru.kamil.orderflow.orderflow.service;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ru.kamil.orderflow.orderflow.dto.UserRegistrationRequest;
import ru.kamil.orderflow.orderflow.dto.UserRegistrationResponse;
import ru.kamil.orderflow.orderflow.entity.User;
import ru.kamil.orderflow.orderflow.entity.UserRole;
import ru.kamil.orderflow.orderflow.exception.UsernameAlreadyExistsException;
import ru.kamil.orderflow.orderflow.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
@Transactional
class UserServiceIntegrationTest {

    // Создаём настоящую PostgreSQL в Docker
    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine")
                    .withDatabaseName("orderflow_test")
                    .withUsername("orderflow_test")
                    .withPassword("orderflow_test");

    // Передаём Spring параметры подключения к контейнеру
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Получаем настоящие Spring-компоненты
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // 1. Проверяем успешную регистрацию и сохранение в PostgreSQL

    @Test
    void shouldRegisterUserAndPersistHashedPassword() {

        // Arrange

        String username = "integration_user";
        String rawPassword = "IntegrationPass123";

        UserRegistrationRequest request = new UserRegistrationRequest(
                username,
                rawPassword
        );

        // Act — выполняем настоящую регистрацию

        UserRegistrationResponse response = userService.register(request);

        // Assert — проверяем DTO ответа

        assertNotNull(response.id());
        assertEquals(username, response.username());
        assertEquals(UserRole.USER, response.role());
        assertNotNull(response.createdAt());

        // Получаем настоящую запись из PostgreSQL

        User savedUser = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AssertionError("User was not saved in PostgreSQL")
                );

        // Проверяем сохранённые данные

        assertEquals(username, savedUser.getUsername());
        assertEquals(UserRole.USER, savedUser.getRole());
        assertTrue(savedUser.isEnabled());

        // Проверяем, что исходный пароль не сохранён

        assertNotEquals(
                rawPassword,
                savedUser.getPasswordHash()
        );

        // Проверяем формат хеша

        assertTrue(
                savedUser.getPasswordHash().startsWith("{bcrypt}")
        );

        // Проверяем, что пароль соответствует сохранённому хешу

        assertTrue(
                passwordEncoder.matches(
                        rawPassword,
                        savedUser.getPasswordHash()
                )
        );
    }


    // 2. Проверяем запрет повторной регистрации

    @Test
    void shouldRejectRegistrationWhenUsernameAlreadyExists() {

        // Arrange

        String username = "duplicate_user";

        UserRegistrationRequest request = new UserRegistrationRequest(
                username,
                "IntegrationPass123"
        );

        // Сначала регистрируем пользователя
        userService.register(request);

        // Act & Assert — повторная регистрация должна вызвать исключение

        assertThrows(
                UsernameAlreadyExistsException.class,
                () -> userService.register(request)
        );

        // Проверяем, что пользователь действительно существует в PostgreSQL

        assertTrue(userRepository.existsByUsername(username));
    }
}
