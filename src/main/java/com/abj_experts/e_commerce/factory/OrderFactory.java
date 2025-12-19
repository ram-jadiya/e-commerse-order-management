package com.abj_experts.e_commerce.factory;

import com.abj_experts.e_commerce.domain.entity.Order;
import com.abj_experts.e_commerce.domain.entity.OrderItem;
import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.dto.mapper.OrderMapper;
import com.abj_experts.e_commerce.dto.request.CreateOrderRequest;
import com.abj_experts.e_commerce.dto.request.OrderItemRequest;
import com.abj_experts.e_commerce.service.pricing.PricingStrategy;
import com.abj_experts.e_commerce.util.OrderNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderFactory {

    private final OrderMapper orderMapper;
    private final OrderNumberGenerator orderNumberGenerator;
    private final PricingStrategy pricingStrategy;

    public Order create(CreateOrderRequest request) {
        Order order = orderMapper.toOrder(request);
        order.setOrderNumber(orderNumberGenerator.generate());
        order.setStatus(OrderStatus.PENDING);

        for (OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = orderMapper.toOrderItem(itemRequest);
            item.calculateSubtotal();
            order.addItem(item);
        }

        pricingStrategy.applyPricing(order);

        return order;
    }
}
