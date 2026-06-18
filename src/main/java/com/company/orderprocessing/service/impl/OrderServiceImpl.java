package com.company.orderprocessing.service.impl;

import com.company.orderprocessing.openapi.model.OrderRequest;
import com.company.orderprocessing.openapi.model.OrderResponse;
import com.company.orderprocessing.entity.Order;
import com.company.orderprocessing.entity.OrderItem;
import com.company.orderprocessing.entity.OrderStatus;
import com.company.orderprocessing.exception.InvalidOrderStateException;
import com.company.orderprocessing.exception.OrderNotFoundException;
import com.company.orderprocessing.mapper.OrderMapper;
import com.company.orderprocessing.repository.OrderRepository;
import com.company.orderprocessing.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = orderMapper.toEntity(request);
        order.setStatus(OrderStatus.PENDING);

        // Clear out any incomplete objects MapStruct might have stubbed out
        order.clearItems();

        BigDecimal totalAmount = BigDecimal.ZERO;
        if (request.getItems() != null) {
            for (var itemReq : request.getItems()) {
                OrderItem item = OrderItem.builder()
                        .productId(itemReq.getProductId())
                        .productName(itemReq.getProductName())
                        .quantity(itemReq.getQuantity())
                        .unitPrice(itemReq.getUnitPrice())
                        .lineTotal(itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())))
                        .order(order)
                        .build();

                order.addItem(item);
                totalAmount = totalAmount.add(item.getLineTotal());
            }
        }
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {}", savedOrder.getId());
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id) {
        Order order = findOrderById(id);
        log.info("Retrieved order: {}", id);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(UUID id, OrderStatus newStatus) {
        Order order = findOrderById(id);
        validateStateTransition(order.getStatus(), newStatus);
        
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        log.info("Order {} status updated to {}", id, newStatus);
        
        return orderMapper.toResponse(updatedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> listOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders = (status != null) 
            ? orderRepository.findByStatus(status, pageable)
            : orderRepository.findAll(pageable);
        return orders.map(orderMapper::toResponse);
    }

    @Override
    @Transactional
    public void cancelOrder(UUID id) {
        Order order = findOrderById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Attempted to cancel order {} in state {}", id, order.getStatus());
            throw new InvalidOrderStateException("Only PENDING orders can be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order {} cancelled successfully", id);
    }

    private Order findOrderById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private void validateStateTransition(OrderStatus current, OrderStatus next) {
        boolean valid = switch (current) {
            case PENDING -> next == OrderStatus.PROCESSING || next == OrderStatus.CANCELLED;
            case PROCESSING -> next == OrderStatus.SHIPPED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            default -> false;
        };
        
        if (!valid) {
            throw new InvalidOrderStateException(
                String.format("Invalid transition from %s to %s", current, next)
            );
        }
    }
}
