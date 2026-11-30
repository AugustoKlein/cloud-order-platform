package com.guto.order_api.order.service;

import com.guto.order_api.infra.exception.InvalidStatusTransitionException;
import com.guto.order_api.infra.exception.OrderNotFoundException;
import com.guto.order_api.order.dtos.CreateOrderRequest;
import com.guto.order_api.order.dtos.OrderResponse;
import com.guto.order_api.order.enums.OrderStatus;
import com.guto.order_api.order.repository.OrderRepository;
import com.guto.order_api.order.repository.entity.Order;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName());
        order.setTotalAmount(request.totalAmount());
        return OrderResponse.from(repository.save(order));
    }

    @Transactional
    public List<OrderResponse> findAll(OrderStatus status) {
        List<Order> orders = (status == null)
                ? repository.findAll()
                : repository.findByStatus(status);
        return orders.stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse findById(Long id) {
        return OrderResponse.from(getOrThrow(id));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = getOrThrow(id);
        validateTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return OrderResponse.from(order); // dirty checking persists it
    }

    private Order getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private void validateTransition(OrderStatus current, OrderStatus next) {
        boolean finalState = current == OrderStatus.DELIVERED || current == OrderStatus.CANCELLED;
        if (finalState) {
            throw new InvalidStatusTransitionException(current, next);
        }
    }
}