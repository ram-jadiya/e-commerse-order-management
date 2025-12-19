package com.abj_experts.e_commerce.controller;

import com.abj_experts.e_commerce.domain.enums.PaymentMethod;
import com.abj_experts.e_commerce.dto.request.AddressRequest;
import com.abj_experts.e_commerce.dto.request.CreateOrderRequest;
import com.abj_experts.e_commerce.dto.request.OrderItemRequest;
import com.abj_experts.e_commerce.dto.response.OrderResponse;
import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private OrderService orderService;

    private CreateOrderRequest createRequest;

    @BeforeEach
    void setUp() {
        createRequest = CreateOrderRequest.builder()
                .customerId("CUST-123")
                .shippingAddress(AddressRequest.builder()
                        .street("123 Main St")
                        .city("Mumbai")
                        .state("Maharashtra")
                        .postalCode("400001")
                        .country("India")
                        .build())
                .items(List.of(OrderItemRequest.builder()
                        .productId("PROD-001")
                        .productName("Test Product")
                        .quantity(2)
                        .unitPrice(new BigDecimal("500.00"))
                        .build()))
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .build();
    }

    @Test
    @DisplayName("Should create order successfully")
    void createOrder_Success() {
        OrderResponse response = orderService.createOrder(createRequest);

        assertThat(response).isNotNull();
        assertThat(response.getCustomerId()).isEqualTo("CUST-123");
        assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.getOrderNumber()).isNotBlank();
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getSubtotal()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Should get order by ID")
    void getOrderById_Success() {
        OrderResponse created = orderService.createOrder(createRequest);

        OrderResponse fetched = orderService.getOrderById(created.getId());

        assertThat(fetched).isNotNull();
        assertThat(fetched.getId()).isEqualTo(created.getId());
        assertThat(fetched.getOrderNumber()).isEqualTo(created.getOrderNumber());
    }

    @Test
    @DisplayName("Should update order status")
    void updateOrderStatus_Success() {
        OrderResponse created = orderService.createOrder(createRequest);

        OrderResponse updated = orderService.updateOrderStatus(created.getId(), OrderStatus.CONFIRMED);

        assertThat(updated.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(updated.getConfirmedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should cancel order")
    void cancelOrder_Success() {
        OrderResponse created = orderService.createOrder(createRequest);

        orderService.cancelOrder(created.getId());

        OrderResponse cancelled = orderService.getOrderById(created.getId());
        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Should calculate pricing correctly")
    void createOrder_CalculatesPricing() {
        OrderResponse response = orderService.createOrder(createRequest);

        // subtotal = 2 * 500 = 1000
        assertThat(response.getSubtotal()).isEqualByComparingTo(new BigDecimal("1000.00"));
        // tax = 1000 * 0.18 = 180
        assertThat(response.getTax()).isEqualByComparingTo(new BigDecimal("180.00"));
        // shipping = 0 (free for orders >= 500)
        assertThat(response.getShippingCost()).isEqualByComparingTo(BigDecimal.ZERO);
        // total = 1000 + 180 + 0 = 1180
        assertThat(response.getTotal()).isEqualByComparingTo(new BigDecimal("1180.00"));
    }
}
