package com.abj_experts.e_commerce.service.impl;

import com.abj_experts.e_commerce.domain.entity.Order;
import com.abj_experts.e_commerce.domain.entity.OrderItem;
import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.dto.mapper.OrderMapper;
import com.abj_experts.e_commerce.dto.request.CreateOrderRequest;
import com.abj_experts.e_commerce.dto.request.OrderItemRequest;
import com.abj_experts.e_commerce.dto.request.UpdateOrderRequest;
import com.abj_experts.e_commerce.dto.response.OrderResponse;
import com.abj_experts.e_commerce.dto.response.PagedResponse;
import com.abj_experts.e_commerce.exception.InvalidOrderStateException;
import com.abj_experts.e_commerce.exception.OrderNotFoundException;
import com.abj_experts.e_commerce.factory.OrderFactory;
import com.abj_experts.e_commerce.repository.OrderRepository;
import com.abj_experts.e_commerce.service.OrderService;
import com.abj_experts.e_commerce.service.pricing.PricingStrategy;
import com.abj_experts.e_commerce.service.statemachine.OrderStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderFactory orderFactory;
    private final OrderMapper orderMapper;
    private final OrderStateMachine stateMachine;
    private final PricingStrategy pricingStrategy;

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        Order order = orderFactory.create(request);
        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully with ID: {} and order number: {}",
                savedOrder.getId(), savedOrder.getOrderNumber());

        return orderMapper.toOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId) {
        log.debug("Fetching order by ID: {}", orderId);

        Order order = findOrderById(orderId);
        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        log.debug("Fetching order by order number: {}", orderNumber);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("orderNumber", orderNumber));

        return orderMapper.toOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getAllOrders(Pageable pageable) {
        log.debug("Fetching all orders with pagination: {}", pageable);

        Page<Order> orderPage = orderRepository.findAll(pageable);
        return orderMapper.toPagedResponse(orderPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getOrdersByCustomerId(String customerId, Pageable pageable) {
        log.debug("Fetching orders for customer: {}", customerId);

        Page<Order> orderPage = orderRepository.findByCustomerId(customerId, pageable);
        return orderMapper.toPagedResponse(orderPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getOrdersByCustomerIdAndStatus(String customerId, OrderStatus status, Pageable pageable) {
        log.debug("Fetching orders for customer: {} with status: {}", customerId, status);

        Page<Order> orderPage = orderRepository.findByCustomerIdAndStatus(customerId, status, pageable);
        return orderMapper.toPagedResponse(orderPage);
    }

    @Override
    public OrderResponse updateOrder(UUID orderId, UpdateOrderRequest request) {
        log.info("Updating order: {}", orderId);

        Order order = findOrderById(orderId);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException(
                    String.format("Cannot update order in %s status. Only PENDING orders can be updated.", order.getStatus())
            );
        }

        if (request.getShippingAddress() != null) {
            order.setShippingAddress(orderMapper.toAddress(request.getShippingAddress()));
        }

        if (request.getPaymentMethod() != null) {
            order.setPaymentMethod(request.getPaymentMethod());
        }

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            order.getItems().clear();

            for (OrderItemRequest itemRequest : request.getItems()) {
                OrderItem item = orderMapper.toOrderItem(itemRequest);
                item.calculateSubtotal();
                order.addItem(item);
            }

            pricingStrategy.applyPricing(order);
        }

        Order updatedOrder = orderRepository.save(order);
        log.info("Order updated successfully: {}", orderId);

        return orderMapper.toOrderResponse(updatedOrder);
    }

    @Override
    public OrderResponse updateOrderStatus(UUID orderId, OrderStatus newStatus) {
        log.info("Updating order {} status to: {}", orderId, newStatus);

        Order order = findOrderById(orderId);
        stateMachine.transition(order, newStatus);

        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated successfully: {} -> {}", orderId, newStatus);

        return orderMapper.toOrderResponse(updatedOrder);
    }

    @Override
    public void cancelOrder(UUID orderId) {
        log.info("Cancelling order: {}", orderId);

        Order order = findOrderById(orderId);

        if (!stateMachine.canTransition(order.getStatus(), OrderStatus.CANCELLED)) {
            throw new InvalidOrderStateException(
                    String.format("Cannot cancel order in %s status", order.getStatus())
            );
        }

        stateMachine.transition(order, OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("Order cancelled successfully: {}", orderId);
    }

    private Order findOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
