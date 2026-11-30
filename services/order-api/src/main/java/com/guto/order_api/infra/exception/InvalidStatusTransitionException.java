package com.guto.order_api.infra.exception;

import com.guto.order_api.order.enums.OrderStatus;

public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("Cannot change status from " + from + " to " + to);
    }
}