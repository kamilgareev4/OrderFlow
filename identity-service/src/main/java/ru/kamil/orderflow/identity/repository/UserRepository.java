package ru.kamil.orderflow.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kamil.orderflow.identity.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
