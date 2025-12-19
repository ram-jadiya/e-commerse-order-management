package com.abj_experts.e_commerce.service.pricing;

import com.abj_experts.e_commerce.domain.entity.Order;

import java.math.BigDecimal;

public interface PricingStrategy {

    BigDecimal calculateTax(BigDecimal subtotal);

    BigDecimal calculateShipping(Order order);

    default void applyPricing(Order order) {
        order.calculateSubtotal();
        order.setTax(calculateTax(order.getSubtotal()));
        order.setShippingCost(calculateShipping(order));
        order.calculateTotal();
    }
}
