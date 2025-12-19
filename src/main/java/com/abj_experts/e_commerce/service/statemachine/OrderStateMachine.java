package com.abj_experts.e_commerce.service.statemachine;

import com.abj_experts.e_commerce.domain.entity.Order;
import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.exception.InvalidOrderStateException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Component
public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
            OrderStatus.PENDING, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    public void transition(Order order, OrderStatus newStatus) {
        OrderStatus currentStatus = order.getStatus();

        if (!canTransition(currentStatus, newStatus)) {
            throw new InvalidOrderStateException(
                    String.format("Cannot transition order from %s to %s", currentStatus, newStatus)
            );
        }

        order.setStatus(newStatus);
        updateLifecycleTimestamp(order, newStatus);
    }

    public boolean canTransition(OrderStatus from, OrderStatus to) {
        return VALID_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    public Set<OrderStatus> getValidTransitions(OrderStatus currentStatus) {
        return VALID_TRANSITIONS.getOrDefault(currentStatus, Set.of());
    }

    private void updateLifecycleTimestamp(Order order, OrderStatus status) {
        Instant now = Instant.now();
        switch (status) {
            case CONFIRMED -> order.setConfirmedAt(now);
            case SHIPPED -> order.setShippedAt(now);
            case DELIVERED -> order.setDeliveredAt(now);
            case CANCELLED -> order.setCancelledAt(now);
            default -> { }
        }
    }
}
