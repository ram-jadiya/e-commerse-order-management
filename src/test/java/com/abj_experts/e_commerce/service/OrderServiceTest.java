package com.abj_experts.e_commerce.service;

import com.abj_experts.e_commerce.domain.entity.Order;
import com.abj_experts.e_commerce.domain.entity.OrderItem;
import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.domain.enums.PaymentMethod;
import com.abj_experts.e_commerce.domain.valueobject.Address;
import com.abj_experts.e_commerce.dto.mapper.OrderMapper;
import com.abj_experts.e_commerce.dto.request.AddressRequest;
import com.abj_experts.e_commerce.dto.request.CreateOrderRequest;
import com.abj_experts.e_commerce.dto.request.OrderItemRequest;
import com.abj_experts.e_commerce.dto.response.OrderResponse;
import com.abj_experts.e_commerce.exception.InvalidOrderStateException;
import com.abj_experts.e_commerce.exception.OrderNotFoundException;
import com.abj_experts.e_commerce.factory.OrderFactory;
import com.abj_experts.e_commerce.repository.OrderRepository;
import com.abj_experts.e_commerce.service.impl.OrderServiceImpl;
import com.abj_experts.e_commerce.service.pricing.PricingStrategy;
import com.abj_experts.e_commerce.service.statemachine.OrderStateMachine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderFactory orderFactory;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderStateMachine stateMachine;

    @Mock
    private PricingStrategy pricingStrategy;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order sampleOrder;
    private OrderResponse sampleResponse;
    private CreateOrderRequest createRequest;

    @BeforeEach
    void setUp() {
        sampleOrder = Order.builder()
                .id(UUID.randomUUID())
                .orderNumber("ORD-20231219-0001")
                .customerId("CUST-123")
                .status(OrderStatus.PENDING)
                .subtotal(new BigDecimal("1000.00"))
                .tax(new BigDecimal("180.00"))
                .shippingCost(BigDecimal.ZERO)
                .total(new BigDecimal("1180.00"))
                .shippingAddress(Address.builder()
                        .street("123 Main St")
                        .city("Mumbai")
                        .state("Maharashtra")
                        .postalCode("400001")
                        .country("India")
                        .build())
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .build();

        sampleResponse = OrderResponse.builder()
                .id(sampleOrder.getId())
                .orderNumber(sampleOrder.getOrderNumber())
                .customerId(sampleOrder.getCustomerId())
                .status(sampleOrder.getStatus())
                .subtotal(sampleOrder.getSubtotal())
                .tax(sampleOrder.getTax())
                .shippingCost(sampleOrder.getShippingCost())
                .total(sampleOrder.getTotal())
                .build();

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
        when(orderFactory.create(any(CreateOrderRequest.class))).thenReturn(sampleOrder);
        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);
        when(orderMapper.toOrderResponse(any(Order.class))).thenReturn(sampleResponse);

        OrderResponse result = orderService.createOrder(createRequest);

        assertThat(result).isNotNull();
        assertThat(result.getCustomerId()).isEqualTo("CUST-123");
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);

        verify(orderFactory).create(createRequest);
        verify(orderRepository).save(sampleOrder);
    }

    @Test
    @DisplayName("Should get order by ID successfully")
    void getOrderById_Success() {
        UUID orderId = sampleOrder.getId();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(orderMapper.toOrderResponse(sampleOrder)).thenReturn(sampleResponse);

        OrderResponse result = orderService.getOrderById(orderId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(orderId);

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("Should throw exception when order not found")
    void getOrderById_NotFound() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(orderId))
                .isInstanceOf(OrderNotFoundException.class);

        verify(orderRepository).findById(orderId);
    }

    @Test
    @DisplayName("Should update order status successfully")
    void updateOrderStatus_Success() {
        UUID orderId = sampleOrder.getId();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);
        when(orderMapper.toOrderResponse(any(Order.class))).thenReturn(sampleResponse);

        OrderResponse result = orderService.updateOrderStatus(orderId, OrderStatus.CONFIRMED);

        assertThat(result).isNotNull();
        verify(stateMachine).transition(sampleOrder, OrderStatus.CONFIRMED);
        verify(orderRepository).save(sampleOrder);
    }

    @Test
    @DisplayName("Should cancel order successfully")
    void cancelOrder_Success() {
        UUID orderId = sampleOrder.getId();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(stateMachine.canTransition(OrderStatus.PENDING, OrderStatus.CANCELLED)).thenReturn(true);

        orderService.cancelOrder(orderId);

        verify(stateMachine).transition(sampleOrder, OrderStatus.CANCELLED);
        verify(orderRepository).save(sampleOrder);
    }

    @Test
    @DisplayName("Should throw exception when cancelling non-cancellable order")
    void cancelOrder_InvalidState() {
        UUID orderId = sampleOrder.getId();
        sampleOrder.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(stateMachine.canTransition(OrderStatus.DELIVERED, OrderStatus.CANCELLED)).thenReturn(false);

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(InvalidOrderStateException.class);

        verify(orderRepository, never()).save(any());
    }
}
