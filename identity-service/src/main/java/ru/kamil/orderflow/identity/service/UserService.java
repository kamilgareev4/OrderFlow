package ru.kamil.orderflow.identity.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.kamil.orderflow.identity.dto.UserRegistrationRequest;
import ru.kamil.orderflow.identity.dto.UserRegistrationResponse;
import ru.kamil.orderflow.identity.entity.UserRole;
import ru.kamil.orderflow.identity.exception.PasswordTooLongException;
import ru.kamil.orderflow.identity.exception.UsernameAlreadyExistsException;
import ru.kamil.orderflow.identity.repository.UserRepository;
import ru.kamil.orderflow.identity.entity.User;
import ru.kamil.orderflow.identity.entity.UserRole;
import ru.kamil.orderflow.identity.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean isUsernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    public UserRegistrationResponse register(
            UserRegistrationRequest request
    ) {

        // 1. Проверяем, не занят ли логин
        if (isUsernameTaken(request.username())) {
            throw new UsernameAlreadyExistsException(
                    request.username()
            );
        }

        // 2. Проверяем ограничение BCrypt по длине входных данных
        int passwordBytes = request.password()
                .getBytes(StandardCharsets.UTF_8).length;

        if (passwordBytes > 72) {
            throw new PasswordTooLongException(
                    "Password must not exceed 72 bytes in UTF-8"
            );
        }

        // 3. Хешируем исходный пароль
        String passwordHash = passwordEncoder.encode(
                request.password()
        );

        // 4. Создаём Entity нового пользователя
        User user = new User(
                request.username(),
                passwordHash,
                UserRole.USER
        );

        // 5. Сохраняем пользователя в PostgreSQL
        User savedUser = userRepository.save(user);

        // 6. Формируем DTO ответа
        return new UserRegistrationResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole(),
                savedUser.getCreatedAt()
        );
    }
}
