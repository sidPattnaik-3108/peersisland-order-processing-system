package com.company.orderprocessing.scheduler;

import com.company.orderprocessing.entity.Order;
import com.company.orderprocessing.entity.OrderStatus;
import com.company.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderStatusSchedulerTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderStatusScheduler scheduler;

    private Order pendingOrder;

    @BeforeEach
    void setUp() {
        pendingOrder = new Order();
        pendingOrder.setId(UUID.randomUUID());
        pendingOrder.setStatus(OrderStatus.PENDING);
    }

    @Test
    void shouldProcessPendingOrders() {

        when(orderRepository.findByStatus(OrderStatus.PENDING))
                .thenReturn(List.of(pendingOrder));

        scheduler.processPendingOrders();

        verify(orderRepository).save(pendingOrder);
    }

    @Test
    void shouldDoNothingWhenNoPendingOrdersExist() {

        when(orderRepository.findByStatus(OrderStatus.PENDING))
                .thenReturn(List.of());

        scheduler.processPendingOrders();

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldContinueProcessingWhenOneOrderFails() {

        Order secondOrder = new Order();
        secondOrder.setId(UUID.randomUUID());
        secondOrder.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByStatus(OrderStatus.PENDING))
                .thenReturn(List.of(pendingOrder, secondOrder));

        doThrow(RuntimeException.class)
                .when(orderRepository)
                .save(pendingOrder);

        scheduler.processPendingOrders();

        verify(orderRepository).save(secondOrder);
    }
}