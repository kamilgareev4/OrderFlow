package ru.kamil.orderflow.orderflow.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.kamil.orderflow.orderflow.entity.Order;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Получить заказы конкретного пользователя
    // Сортировка от новых к старым, с пагинацией
    Page<Order> findAllByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // Найти конкретный заказ, принадлежащий конкретному пользователю
    Optional<Order> findByIdAndUser_Id(Long orderId, Long userId);
}
