package com.abj_experts.e_commerce.service;

import com.abj_experts.e_commerce.domain.entity.Order;
import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.exception.InvalidOrderStateException;
import com.abj_experts.e_commerce.service.statemachine.OrderStateMachine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStateMachineTest {

    private OrderStateMachine stateMachine;
    private Order order;

    @BeforeEach
    void setUp() {
        stateMachine = new OrderStateMachine();
        order = Order.builder()
                .status(OrderStatus.PENDING)
                .build();
    }

    @ParameterizedTest
    @DisplayName("Should allow valid state transitions")
    @CsvSource({
            "PENDING, CONFIRMED, true",
            "PENDING, CANCELLED, true",
            "CONFIRMED, SHIPPED, true",
            "CONFIRMED, CANCELLED, true",
            "SHIPPED, DELIVERED, true",
            "PENDING, SHIPPED, false",
            "PENDING, DELIVERED, false",
            "CONFIRMED, DELIVERED, false",
            "SHIPPED, CANCELLED, false",
            "DELIVERED, CANCELLED, false",
            "CANCELLED, PENDING, false"
    })
    void canTransition_ValidatesCorrectly(String from, String to, boolean expected) {
        OrderStatus fromStatus = OrderStatus.valueOf(from);
        OrderStatus toStatus = OrderStatus.valueOf(to);

        boolean result = stateMachine.canTransition(fromStatus, toStatus);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    @DisplayName("Should transition from PENDING to CONFIRMED")
    void transition_PendingToConfirmed_Success() {
        order.setStatus(OrderStatus.PENDING);

        stateMachine.transition(order, OrderStatus.CONFIRMED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.getConfirmedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should transition from CONFIRMED to SHIPPED")
    void transition_ConfirmedToShipped_Success() {
        order.setStatus(OrderStatus.CONFIRMED);

        stateMachine.transition(order, OrderStatus.SHIPPED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
        assertThat(order.getShippedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should transition from SHIPPED to DELIVERED")
    void transition_ShippedToDelivered_Success() {
        order.setStatus(OrderStatus.SHIPPED);

        stateMachine.transition(order, OrderStatus.DELIVERED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        assertThat(order.getDeliveredAt()).isNotNull();
    }

    @Test
    @DisplayName("Should transition to CANCELLED and set timestamp")
    void transition_ToCancelled_SetsTimestamp() {
        order.setStatus(OrderStatus.PENDING);

        stateMachine.transition(order, OrderStatus.CANCELLED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getCancelledAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw exception for invalid transition")
    void transition_InvalidTransition_ThrowsException() {
        order.setStatus(OrderStatus.DELIVERED);

        assertThatThrownBy(() -> stateMachine.transition(order, OrderStatus.CANCELLED))
                .isInstanceOf(InvalidOrderStateException.class)
                .hasMessageContaining("Cannot transition");
    }

    @Test
    @DisplayName("Should return valid transitions for PENDING status")
    void getValidTransitions_ForPending() {
        var transitions = stateMachine.getValidTransitions(OrderStatus.PENDING);

        assertThat(transitions)
                .containsExactlyInAnyOrder(OrderStatus.CONFIRMED, OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Should return empty set for DELIVERED status")
    void getValidTransitions_ForDelivered() {
        var transitions = stateMachine.getValidTransitions(OrderStatus.DELIVERED);

        assertThat(transitions).isEmpty();
    }
}
