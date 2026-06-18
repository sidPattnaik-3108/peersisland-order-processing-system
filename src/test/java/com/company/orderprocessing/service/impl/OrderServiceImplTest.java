package com.company.orderprocessing.service.impl;

import com.company.orderprocessing.entity.Order;
import com.company.orderprocessing.entity.OrderStatus;
import com.company.orderprocessing.mapper.OrderMapper;
import com.company.orderprocessing.openapi.model.OrderRequest;
import com.company.orderprocessing.openapi.model.OrderResponse;
import com.company.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderMapper orderMapper;
    @InjectMocks private OrderServiceImpl orderService;

    @Test
    void createOrder_ShouldReturnSavedOrder() {
        // Arrange
        OrderRequest request = new OrderRequest(); // Populate with test data
        Order entity = new Order();
        entity.setId(UUID.randomUUID());

        when(orderMapper.toEntity(any())).thenReturn(entity);
        when(orderRepository.save(any())).thenReturn(entity);
        when(orderMapper.toResponse(any())).thenReturn(new OrderResponse());

        // Act
        OrderResponse response = orderService.createOrder(request);

        // Assert
        assertNotNull(response);
        verify(orderRepository, times(1)).save(any());
    }
}