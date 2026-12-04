
package ru.kamil.orderflow.orderflow.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import ru.kamil.orderflow.orderflow.entity.User;
import ru.kamil.orderflow.orderflow.entity.UserRole;
import ru.kamil.orderflow.orderflow.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderFlowUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderFlowUserDetailsService userDetailsService;


    // 1. Пользователь найден

    @Test
    void shouldReturnUserDetailsWhenUserExists() {

        // Arrange

        String username = "kamil";
        String passwordHash = "encoded-password-hash";

        User user = new User(
                username,
                passwordHash,
                UserRole.USER
        );

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));

        // Act

        UserDetails result =
                userDetailsService.loadUserByUsername(username);

        // Assert

        assertNotNull(result);

        assertEquals(username, result.getUsername());

        assertEquals(passwordHash, result.getPassword());

        assertTrue(result.isEnabled());

        assertTrue(
                result.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_USER")
                        )
        );

        // Verify

        verify(userRepository).findByUsername(username);
    }


    // 2. Пользователь не найден

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange

        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        // Act & Assert

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(username)
        );

        assertEquals("User not found", exception.getMessage());

        // Verify

        verify(userRepository).findByUsername(username);
    }


    // 3. Пользователь отключён

    @Test
    void shouldReturnDisabledUserDetailsWhenUserIsDisabled() {

        // Arrange

        String username = "disabled_user";

        User user = new User(
                username,
                "encoded-password-hash",
                UserRole.USER
        );

        // Устанавливаем enabled = false для тестового объекта.
        // В Entity пока нет публичного метода отключения аккаунта.
        ReflectionTestUtils.setField(user, "enabled", false);

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));

        // Act

        UserDetails result =
                userDetailsService.loadUserByUsername(username);

        // Assert

        assertNotNull(result);

        assertEquals(username, result.getUsername());

        assertFalse(result.isEnabled());

        // Verify

        verify(userRepository).findByUsername(username);
    }
}
