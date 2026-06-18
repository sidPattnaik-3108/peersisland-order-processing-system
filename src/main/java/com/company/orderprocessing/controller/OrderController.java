package com.company.orderprocessing.controller;

import com.company.orderprocessing.openapi.api.OrdersApi;
import com.company.orderprocessing.openapi.model.OrderRequest;
import com.company.orderprocessing.openapi.model.OrderResponse;
import com.company.orderprocessing.openapi.model.OrderStatusUpdateRequest;
import com.company.orderprocessing.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class OrderController implements OrdersApi {

    private final OrderService orderService;

    @Override
    public ResponseEntity<Void> cancelOrder(UUID id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<OrderResponse> createOrder(OrderRequest orderRequest) {
        return new ResponseEntity<>(orderService.createOrder(orderRequest), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<OrderResponse> getOrder(UUID id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @Override
    public ResponseEntity<List<OrderResponse>> listOrders(com.company.orderprocessing.openapi.model.OrderStatus status, Integer page, Integer size) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(page != null ? page : 0, size != null ? size : 20);
        com.company.orderprocessing.entity.OrderStatus enumStatus = null;
        if (status != null) {
            enumStatus = com.company.orderprocessing.entity.OrderStatus.valueOf(status.name());
        }
        return ResponseEntity.ok(orderService.listOrders(enumStatus, pageRequest).getContent());
    }

    @Override
    public ResponseEntity<OrderResponse> updateOrderStatus(UUID id, OrderStatusUpdateRequest request) {
        com.company.orderprocessing.entity.OrderStatus entityStatus = 
            com.company.orderprocessing.entity.OrderStatus.valueOf(request.getStatus().name());
        return ResponseEntity.ok(orderService.updateOrderStatus(id, entityStatus));
    }
}
