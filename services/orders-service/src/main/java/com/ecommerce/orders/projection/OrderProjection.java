package com.ecommerce.orders.projection;

import com.ecommerce.events.OrderCreatedEvent;
import com.ecommerce.events.OrderStatusUpdatedEvent;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.query.GetAllOrdersQuery;
import com.ecommerce.orders.query.GetOrderByIdQuery;
import com.ecommerce.orders.repository.OrderRepository;
import com.ecommerce.orders.service.NotificationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OrderProjection - Handles events and builds the read model
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderProjection {

    private final OrderRepository orderRepository;
    private final NotificationEventPublisher notificationPublisher;

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Projecting OrderCreatedEvent for order: {}", event.getOrderId());
        
        Order order = new Order();
        order.setOrderId(event.getOrderId());
        order.setCustomerId(event.getCustomerId());
        order.setProductId(event.getProductId());
        order.setProductName(event.getProductName());
        order.setQuantity(event.getQuantity());
        order.setTotalAmount(event.getTotalAmount());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        
        orderRepository.save(order);
        
        // Publish notification event to RabbitMQ
        notificationPublisher.publishOrderCreated(
            event.getOrderId(),
            event.getCustomerId(),
            event.getProductName(),
            event.getQuantity(),
            event.getTotalAmount()
        );
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        log.info("Projecting OrderStatusUpdatedEvent for order: {}", event.getOrderId());
        
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            String oldStatus = order.getStatus();
            order.setStatus(event.getNewStatus());
            orderRepository.save(order);
            
            // Publish notification event to RabbitMQ
            notificationPublisher.publishOrderStatusChanged(
                event.getOrderId(),
                order.getCustomerId(),
                oldStatus,
                event.getNewStatus()
            );
        });
    }

    @QueryHandler
    public List<Order> handle(GetAllOrdersQuery query) {
        log.info("Handling GetAllOrdersQuery");
        return orderRepository.findAll();
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {
        log.info("Handling GetOrderByIdQuery for: {}", query.getOrderId());
        return orderRepository.findById(query.getOrderId())
            .orElseThrow(() -> new RuntimeException("Order not found: " + query.getOrderId()));
    }
}
