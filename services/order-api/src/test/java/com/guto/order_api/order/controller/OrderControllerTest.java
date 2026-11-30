package com.guto.order_api.order.controller;


import com.guto.order_api.infra.exception.InvalidStatusTransitionException;
import com.guto.order_api.infra.exception.OrderNotFoundException;
import com.guto.order_api.order.dtos.CreateOrderRequest;
import com.guto.order_api.order.dtos.OrderResponse;
import com.guto.order_api.order.enums.OrderStatus;
import com.guto.order_api.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService service;

    private OrderResponse response(Long id, OrderStatus status) {
        return new OrderResponse(id, "Maria", new BigDecimal("150.00"), status, Instant.now(), null);
    }

    @Test
    void create_shouldReturn201WithLocation() throws Exception {
        when(service.create(any())).thenReturn(response(1L, OrderStatus.PENDING));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateOrderRequest("Maria", new BigDecimal("150.00")))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void create_withInvalidBody_shouldReturn400() throws Exception {
        String invalid = """
                {"customerName": "", "totalAmount": -5}
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void list_shouldPassStatusFilter() throws Exception {
        when(service.findAll(OrderStatus.PAID))
                .thenReturn(List.of(response(2L, OrderStatus.PAID)));

        mockMvc.perform(get("/api/orders").param("status", "PAID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("PAID"));
    }

    @Test
    void get_whenMissing_shouldReturn404() throws Exception {
        when(service.findById(99L)).thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(get("/api/orders/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Order not found: 99"));
    }

    @Test
    void updateStatus_shouldReturn200() throws Exception {
        when(service.updateStatus(1L, OrderStatus.SHIPPED))
                .thenReturn(response(1L, OrderStatus.SHIPPED));

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "SHIPPED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
    }

    @Test
    void updateStatus_onInvalidTransition_shouldReturn409() throws Exception {
        when(service.updateStatus(eq(1L), any()))
                .thenThrow(new InvalidStatusTransitionException(OrderStatus.DELIVERED, OrderStatus.PENDING));

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "PENDING"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void updateStatus_withNullStatus_shouldReturn400() throws Exception {
        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}