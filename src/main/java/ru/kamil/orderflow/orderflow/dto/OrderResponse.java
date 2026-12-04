
package ru.kamil.orderflow.orderflow.dto;

import ru.kamil.orderflow.orderflow.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(

        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemResponse> items

) {
}
