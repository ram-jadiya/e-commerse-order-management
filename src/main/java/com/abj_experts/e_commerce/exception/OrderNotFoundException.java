package com.abj_experts.e_commerce.exception;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }

    public OrderNotFoundException(UUID orderId) {
        super(String.format("Order not found with ID: %s", orderId));
    }

    public OrderNotFoundException(String field, String value) {
        super(String.format("Order not found with %s: %s", field, value));
    }
}
