
package ru.kamil.orderflow.orderflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.kamil.orderflow.orderflow.dto.*;
import ru.kamil.orderflow.orderflow.entity.*;
import ru.kamil.orderflow.orderflow.exception.*;
import ru.kamil.orderflow.orderflow.repository.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse createOrder(
            String username,
            OrderCreateRequest request
    ) {

        // 1. Находим пользователя
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));

        // 2. Получаем ID всех товаров из запроса
        List<Long> productIds = request.items()
                .stream()
                .map(OrderItemRequest::productId)
                .toList();

        // 3. Проверяем, что один товар не повторяется в заказе
        Set<Long> uniqueIds = new HashSet<>();

        for (Long productId : productIds) {
            if (!uniqueIds.add(productId)) {
                throw new DuplicateProductInOrderException(productId);
            }
        }

        // 4. Сортируем ID перед получением блокировок
        List<Long> sortedProductIds = productIds.stream()
                .sorted()
                .toList();

        // 5. Получаем товары с блокировкой строк в БД
        List<Product> products = productRepository
                .findAllByIdsForUpdate(sortedProductIds);

        // 6. Создаём Map для быстрого поиска Product по ID
        Map<Long, Product> productsById = products.stream()
                .collect(Collectors.toMap(
                        Product::getId,
                        Function.identity()
                ));

        // 7. Проверяем, что все товары существуют
        for (Long productId : productIds) {
            if (!productsById.containsKey(productId)) {
                throw new ProductNotFoundException(productId);
            }
        }

        // 8. Создаём новый заказ
        Order order = new Order(user);

        // 9. Формируем позиции заказа и уменьшаем остатки
        for (OrderItemRequest itemRequest : request.items()) {

            Product product = productsById.get(itemRequest.productId());

            Integer requestedQuantity = itemRequest.quantity();
            Integer availableQuantity = product.getStockQuantity();

            // Проверяем наличие товара на складе
            if (availableQuantity < requestedQuantity) {
                throw new InsufficientStockException(
                        product.getId(),
                        requestedQuantity,
                        availableQuantity
                );
            }

            // Уменьшаем остаток товара
            product.setStockQuantity(
                    availableQuantity - requestedQuantity
            );

            // Создаём позицию с ценой на момент покупки
            OrderItem orderItem = new OrderItem(
                    product,
                    requestedQuantity,
                    product.getPrice()
            );

            // Добавляем позицию в заказ
            order.addItem(orderItem);
        }

        // 10. Сохраняем заказ вместе с позициями
        Order savedOrder = orderRepository.save(order);

        // 11. Формируем DTO ответа
        return toResponse(savedOrder);
    }

    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> {

                    BigDecimal lineTotal = item.getUnitPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

                    return new OrderItemResponse(
                            item.getProduct().getId(),
                            item.getProductName(),
                            item.getUnitPrice(),
                            item.getQuantity(),
                            lineTotal
                    );
                })
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items
        );
    }
}
