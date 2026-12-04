
package ru.kamil.orderflow.orderflow.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    private final PasswordEncoder passwordEncoder =
            new PasswordEncoderConfig().passwordEncoder();

    @Test
    void shouldEncodePasswordAndMatchIt() {

        // Arrange — исходный пароль
        String password = "OrderFlow-Password-123";

        // Act — преобразуем пароль в хеш
        String encodedPassword = passwordEncoder.encode(password);

        // Assert — хеш не должен совпадать с исходным паролем
        assertNotEquals(password, encodedPassword);

        // Проверяем, что используется BCrypt
        assertTrue(encodedPassword.startsWith("{bcrypt}"));

        // Проверяем правильный пароль
        assertTrue(passwordEncoder.matches(password, encodedPassword));

        // Проверяем неправильный пароль
        assertFalse(passwordEncoder.matches(
                "wrong-password",
                encodedPassword
        ));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        // Arrange
        String password = "OrderFlow-Password-123";

        // Act — дважды хешируем один пароль
        String firstHash = passwordEncoder.encode(password);
        String secondHash = passwordEncoder.encode(password);

        // Assert — хеши должны отличаться из-за случайной соли
        assertNotEquals(firstHash, secondHash);

        // Но оба хеша должны соответствовать исходному паролю
        assertTrue(passwordEncoder.matches(password, firstHash));
        assertTrue(passwordEncoder.matches(password, secondHash));
    }
}
