
package ru.kamil.orderflow.orderflow.dto;

import java.math.BigDecimal;

public record OrderItemResponse(

        Long productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal

) {
}
