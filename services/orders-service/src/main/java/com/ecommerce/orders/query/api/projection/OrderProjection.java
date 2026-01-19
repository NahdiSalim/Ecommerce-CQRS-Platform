package com.ecommerce.orders.query.api.projection;

import com.ecommerce.events.OrderCreatedEvent;
import com.ecommerce.events.OrderStatusUpdatedEvent;
import com.ecommerce.orders.query.api.entity.Order;
import com.ecommerce.orders.query.api.queries.GetAllOrdersQuery;
import com.ecommerce.orders.query.api.queries.GetOrderByIdQuery;
import com.ecommerce.orders.query.api.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderProjection {

    private final OrderRepository orderRepository;

    @EventHandler
    public void on(OrderCreatedEvent event) {
        log.info("Handling OrderCreatedEvent for order: {}", event.getOrderId());
        
        Order order = new Order();
        order.setOrderId(event.getOrderId());
        order.setCustomerId(event.getCustomerId());
        order.setProductId(event.getProductId());
        order.setQuantity(event.getQuantity());
        order.setTotalAmount(event.getTotalAmount());
        order.setStatus("PENDING");
        
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        log.info("Handling OrderStatusUpdatedEvent for order: {}", event.getOrderId());
        
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setStatus(event.getNewStatus());
            orderRepository.save(order);
        });
    }

    @QueryHandler
    public List<Order> handle(GetAllOrdersQuery query) {
        return orderRepository.findAll();
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {
        return orderRepository.findById(query.getOrderId())
            .orElseThrow(() -> new RuntimeException("Order not found: " + query.getOrderId()));
    }
}
