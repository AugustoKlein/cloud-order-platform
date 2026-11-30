package com.guto.order_api.order.service;

import com.guto.order_api.infra.exception.InvalidStatusTransitionException;
import com.guto.order_api.infra.exception.OrderNotFoundException;
import com.guto.order_api.order.dtos.CreateOrderRequest;
import com.guto.order_api.order.dtos.OrderResponse;
import com.guto.order_api.order.enums.OrderStatus;
import com.guto.order_api.order.repository.OrderRepository;
import com.guto.order_api.order.repository.entity.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @InjectMocks
    private OrderService service;

    private Order order(Long id, OrderStatus status) {
        Order o = new Order();
        o.setId(id);
        o.setCustomerName("Maria");
        o.setTotalAmount(new BigDecimal("150.00"));
        o.setStatus(status);
        return o;
    }

    @Test
    void create_shouldSaveAndReturnOrder() {
        CreateOrderRequest request = new CreateOrderRequest("Maria", new BigDecimal("150.00"));
        when(repository.save(any(Order.class))).thenAnswer(inv -> {
            Order saved = inv.getArgument(0);
            saved.setId(1L);
            saved.setStatus(OrderStatus.PENDING); // normally set by @PrePersist
            return saved;
        });

        OrderResponse response = service.create(request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getCustomerName()).isEqualTo("Maria");
        assertThat(captor.getValue().getTotalAmount()).isEqualByComparingTo("150.00");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void findAll_withoutStatus_shouldReturnAllOrders() {
        when(repository.findAll()).thenReturn(List.of(
                order(1L, OrderStatus.PENDING),
                order(2L, OrderStatus.PAID)));

        List<OrderResponse> result = service.findAll(null);

        assertThat(result).hasSize(2);
        verify(repository, never()).findByStatus(any());
    }

    @Test
    void findAll_withStatus_shouldFilterByStatus() {
        when(repository.findByStatus(OrderStatus.PAID))
                .thenReturn(List.of(order(2L, OrderStatus.PAID)));

        List<OrderResponse> result = service.findAll(OrderStatus.PAID);

        assertThat(result)
                .extracting(OrderResponse::status)
                .containsOnly(OrderStatus.PAID);
        verify(repository, never()).findAll();
    }

    @Test
    void findById_whenExists_shouldReturnOrder() {
        when(repository.findById(1L)).thenReturn(Optional.of(order(1L, OrderStatus.PENDING)));

        OrderResponse response = service.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void findById_whenMissing_shouldThrowNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateStatus_whenValid_shouldChangeStatus() {
        Order existing = order(1L, OrderStatus.PENDING);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        OrderResponse response = service.updateStatus(1L, OrderStatus.PAID);

        assertThat(response.status()).isEqualTo(OrderStatus.PAID);
        assertThat(existing.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"DELIVERED", "CANCELLED"})
    void updateStatus_fromFinalState_shouldThrow(OrderStatus finalState) {
        when(repository.findById(1L)).thenReturn(Optional.of(order(1L, finalState)));

        assertThatThrownBy(() -> service.updateStatus(1L, OrderStatus.PENDING))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void updateStatus_whenMissing_shouldThrowNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateStatus(99L, OrderStatus.PAID))
                .isInstanceOf(OrderNotFoundException.class);
    }
}