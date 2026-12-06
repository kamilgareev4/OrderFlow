
package ru.kamil.orderflow.orderflow.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.kamil.orderflow.orderflow.entity.User;
import ru.kamil.orderflow.orderflow.exception.PasswordTooLongException;
import ru.kamil.orderflow.orderflow.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import ru.kamil.orderflow.orderflow.dto.UserRegistrationRequest;
import ru.kamil.orderflow.orderflow.dto.UserRegistrationResponse;
import ru.kamil.orderflow.orderflow.entity.UserRole;
import ru.kamil.orderflow.orderflow.exception.UsernameAlreadyExistsException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldReturnUserWhenUsernameExists() {

        // Arrange

        String username = "kamil";

        User user = mock(User.class);

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));

        // Act

        Optional<User> result = userService.findByUsername(username);

        // Assert

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertSame(user, result.get());

        // Verify

        verify(userRepository).findByUsername(username);
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {

        // Arrange

        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        // Act

        Optional<User> result = userService.findByUsername(username);

        // Assert

        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify

        verify(userRepository).findByUsername(username);
    }

    @Test
    void shouldReturnTrueWhenUsernameExists() {

        // Arrange — подготавливаем тестовые данные

        String username = "kamil"; // Логин, который будем проверять

        // Настраиваем Mock Repository:
        // при проверке логина "kamil" он должен вернуть true
        when(userRepository.existsByUsername(username))
                .thenReturn(true);

        // Act — вызываем настоящий метод нашего UserService
        boolean result = userService.isUsernameTaken(username);

        // Assert — проверяем, что сервис вернул true
        assertTrue(result);

        // Verify — проверяем, что сервис обратился к Repository
        // именно с тем логином, который мы передали
        verify(userRepository).existsByUsername(username);
    }

    @Test
    void shouldReturnFalseWhenUsernameDoesNotExist() {

        // Arrange — подготавливаем тестовые данные

        String username = "unknown"; // Логин, которого нет в базе

        // Настраиваем Mock Repository:
        // при проверке логина "unknown" он должен вернуть false
        when(userRepository.existsByUsername(username))
                .thenReturn(false);

        // Act — вызываем настоящий метод нашего UserService
        boolean result = userService.isUsernameTaken(username);

        // Assert — проверяем, что сервис вернул false
        assertFalse(result);

        // Verify — проверяем обращение к Repository
        verify(userRepository).existsByUsername(username);
    }

    @Test
    void shouldRegisterUserWithEncodedPassword() {

        // Arrange — подготавливаем тестовые данные

        String username = "kamil";
        String rawPassword = "secure-password-123";
        String encodedPassword = "{bcrypt}$2a$10$test-hash";

        UserRegistrationRequest request = new UserRegistrationRequest(
                username,
                rawPassword
        );

        // Настраиваем Repository: логин свободен
        when(userRepository.existsByUsername(username))
                .thenReturn(false);

        // Настраиваем PasswordEncoder: возвращает тестовый хеш
        when(passwordEncoder.encode(rawPassword))
                .thenReturn(encodedPassword);

        // Настраиваем save(): возвращаем переданный объект User
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act — выполняем регистрацию

        UserRegistrationResponse result = userService.register(request);

        // Assert — проверяем DTO ответа

        assertEquals(username, result.username());
        assertEquals(UserRole.USER, result.role());
        assertNotNull(result.createdAt());

        // Получаем Entity, которую сервис передал в Repository
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        // Проверяем данные сохранённой Entity

        assertEquals(username, savedUser.getUsername());
        assertEquals(encodedPassword, savedUser.getPasswordHash());
        assertNotEquals(rawPassword, savedUser.getPasswordHash());
        assertEquals(UserRole.USER, savedUser.getRole());

        // Verify — проверяем взаимодействие компонентов

        verify(userRepository).existsByUsername(username);
        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(any(User.class));
    }


    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {

        // Arrange

        String username = "kamil";

        UserRegistrationRequest request = new UserRegistrationRequest(
                username,
                "secure-password-123"
        );

        // Repository сообщает, что пользователь уже существует
        when(userRepository.existsByUsername(username))
                .thenReturn(true);

        // Act & Assert — ожидаем исключение

        UsernameAlreadyExistsException exception = assertThrows(
                UsernameAlreadyExistsException.class,
                () -> userService.register(request)
        );

        assertEquals(
                "Username '" + username + "' is already taken",
                exception.getMessage()
        );

        // Verify — пароль не должен хешироваться
        verify(passwordEncoder, never()).encode(anyString());

        // Пользователь не должен сохраняться
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectPasswordExceedingBcryptLimit() {

        // Arrange

        String username = "kamil";

        // Создаём пароль длиной 73 байта в UTF-8
        String longPassword = "a".repeat(73);

        UserRegistrationRequest request = new UserRegistrationRequest(
                username,
                longPassword
        );

        // Логин свободен
        when(userRepository.existsByUsername(username))
                .thenReturn(false);

        // Act & Assert

        PasswordTooLongException exception = assertThrows(
                PasswordTooLongException.class,
                () -> userService.register(request)
        );

        assertEquals(
                "Password must not exceed 72 bytes in UTF-8",
                exception.getMessage()
        );

        // Encoder не должен получать слишком длинный пароль
        verify(passwordEncoder, never()).encode(anyString());

        // Сохранение пользователя не должно происходить
        verify(userRepository, never()).save(any(User.class));
    }
}
