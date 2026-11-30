package com.guto.order_api.order.repository;

import com.guto.order_api.order.enums.OrderStatus;
import com.guto.order_api.order.repository.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);
}