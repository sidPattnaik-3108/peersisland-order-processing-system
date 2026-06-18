package com.company.orderprocessing.scheduler;

import com.company.orderprocessing.entity.Order;
import com.company.orderprocessing.entity.OrderStatus;
import com.company.orderprocessing.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderStatusScheduler {

    private final OrderRepository orderRepository;

    @Scheduled(fixedRateString = "${order.scheduler.fixed-rate}")
    @Transactional
    public void processPendingOrders() {
        MDC.put("correlationId", "SCHEDULER-" + UUID.randomUUID().toString().substring(0,8));
        try {
            log.info("Starting scheduled job: Transitioning PENDING orders to PROCESSING");
            
            List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
            if (pendingOrders.isEmpty()) {
                log.info("No PENDING orders found. Scheduler completed.");
                return;
            }

            int count = 0;
            for (Order order : pendingOrders) {
                try {
                    order.setStatus(OrderStatus.PROCESSING);
                    orderRepository.save(order);
                    count++;
                } catch (Exception e) {
                    log.error("Failed to process order {}", order.getId(), e);
                }
            }
            log.info("Successfully processed {}/{} orders.", count, pendingOrders.size());
        } finally {
            MDC.clear();
        }
    }
}
