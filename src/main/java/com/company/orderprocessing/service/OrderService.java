package com.company.orderprocessing.service;

import com.company.orderprocessing.openapi.model.OrderRequest;
import com.company.orderprocessing.openapi.model.OrderResponse;
import com.company.orderprocessing.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    OrderResponse getOrder(UUID id);
    OrderResponse updateOrderStatus(UUID id, OrderStatus newStatus);
    Page<OrderResponse> listOrders(OrderStatus status, Pageable pageable);
    void cancelOrder(UUID id);
}
