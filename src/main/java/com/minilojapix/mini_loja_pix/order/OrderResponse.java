package com.minilojapix.mini_loja_pix.order;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long id,
        String productName,
        int quantity,
        String customerName,
        BigDecimal totalAmount,
        OrderStatus status,
        Instant createdAt
) {
    public static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getProduct().getName(),
                order.getQuantity(),
                order.getCustomerName(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt());
    }
}
