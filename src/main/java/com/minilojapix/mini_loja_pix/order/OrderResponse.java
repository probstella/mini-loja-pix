package com.minilojapix.mini_loja_pix.order;

import com.minilojapix.mini_loja_pix.payment.Payment;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long id,
        String productName,
        int quantity,
        String customerName,
        BigDecimal totalAmount,
        OrderStatus status,
        Instant createdAt,
        PixInfo pix
) {
    public record PixInfo(String qrCode, String qrCodeImg, String payUrl) {
    }

    public static OrderResponse from(CustomerOrder order) {
        return from(order, null);
    }

    public static OrderResponse from(CustomerOrder order, Payment payment) {
        PixInfo pix = payment == null ? null
                : new PixInfo(payment.getQrCode(), payment.getQrCodeImg(), payment.getPayUrl());
        return new OrderResponse(
                order.getId(),
                order.getProduct().getName(),
                order.getQuantity(),
                order.getCustomerName(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                pix);
    }
}
