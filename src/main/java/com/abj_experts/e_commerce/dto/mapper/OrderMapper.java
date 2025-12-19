package com.abj_experts.e_commerce.dto.mapper;

import com.abj_experts.e_commerce.domain.entity.Order;
import com.abj_experts.e_commerce.domain.entity.OrderItem;
import com.abj_experts.e_commerce.domain.valueobject.Address;
import com.abj_experts.e_commerce.dto.request.AddressRequest;
import com.abj_experts.e_commerce.dto.request.CreateOrderRequest;
import com.abj_experts.e_commerce.dto.request.OrderItemRequest;
import com.abj_experts.e_commerce.dto.response.AddressResponse;
import com.abj_experts.e_commerce.dto.response.OrderItemResponse;
import com.abj_experts.e_commerce.dto.response.OrderResponse;
import com.abj_experts.e_commerce.dto.response.PagedResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    AddressResponse toAddressResponse(Address address);

    Address toAddress(AddressRequest request);

    OrderItemResponse toOrderItemResponse(OrderItem item);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    OrderItem toOrderItem(OrderItemRequest request);

    List<OrderItemResponse> toOrderItemResponseList(List<OrderItem> items);

    List<OrderItem> toOrderItemList(List<OrderItemRequest> requests);

    @Mapping(target = "shippingAddress", source = "shippingAddress")
    @Mapping(target = "items", source = "items")
    OrderResponse toOrderResponse(Order order);

    List<OrderResponse> toOrderResponseList(List<Order> orders);

    default PagedResponse<OrderResponse> toPagedResponse(Page<Order> page) {
        return PagedResponse.<OrderResponse>builder()
                .content(toOrderResponseList(page.getContent()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderNumber", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "tax", ignore = true)
    @Mapping(target = "shippingCost", ignore = true)
    @Mapping(target = "total", ignore = true)
    @Mapping(target = "confirmedAt", ignore = true)
    @Mapping(target = "shippedAt", ignore = true)
    @Mapping(target = "deliveredAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "shippingAddress", source = "shippingAddress")
    Order toOrder(CreateOrderRequest request);
}
