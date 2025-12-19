package com.abj_experts.e_commerce.service;

import com.abj_experts.e_commerce.domain.enums.OrderStatus;
import com.abj_experts.e_commerce.dto.request.CreateOrderRequest;
import com.abj_experts.e_commerce.dto.request.UpdateOrderRequest;
import com.abj_experts.e_commerce.dto.response.OrderResponse;
import com.abj_experts.e_commerce.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(UUID orderId);

    OrderResponse getOrderByOrderNumber(String orderNumber);

    PagedResponse<OrderResponse> getAllOrders(Pageable pageable);

    PagedResponse<OrderResponse> getOrdersByCustomerId(String customerId, Pageable pageable);

    PagedResponse<OrderResponse> getOrdersByCustomerIdAndStatus(String customerId, OrderStatus status, Pageable pageable);

    OrderResponse updateOrder(UUID orderId, UpdateOrderRequest request);

    OrderResponse updateOrderStatus(UUID orderId, OrderStatus newStatus);

    void cancelOrder(UUID orderId);
}
