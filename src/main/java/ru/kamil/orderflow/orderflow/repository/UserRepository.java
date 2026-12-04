package ru.kamil.orderflow.orderflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kamil.orderflow.orderflow.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
