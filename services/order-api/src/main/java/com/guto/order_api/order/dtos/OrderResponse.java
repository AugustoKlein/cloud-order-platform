package com.guto.order_api.order.dtos;

import com.guto.order_api.order.enums.OrderStatus;
import com.guto.order_api.order.repository.entity.Order;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long id,
        String customerName,
        BigDecimal totalAmount,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomerName(), o.getTotalAmount(),
                o.getStatus(), o.getCreatedAt(), o.getUpdatedAt());
    }
}