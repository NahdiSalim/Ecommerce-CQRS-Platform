package com.ecommerce.orders.service;

import com.ecommerce.orders.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishOrderCreated(String orderId, String customerId, String productName, Integer quantity, BigDecimal totalAmount) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "ORDER_CREATED");
            event.put("entityId", orderId);
            event.put("entityType", "ORDER");
            event.put("recipient", customerId);
            event.put("subject", "Order Confirmed");
            event.put("message", String.format("Your order #%s has been placed! Product: %s, Quantity: %d, Total: $%.2f", 
                orderId.substring(0, 8) + "...", productName, quantity, totalAmount));
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("metadata", Map.of("orderId", orderId, "productName", productName, "quantity", quantity));

            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "order.created", event);
            log.info("📤 Published ORDER_CREATED event for order: {}", orderId);
        } catch (Exception e) {
            log.error("❌ Failed to publish order created event: {}", e.getMessage(), e);
        }
    }

    public void publishOrderStatusChanged(String orderId, String customerId, String oldStatus, String newStatus) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "ORDER_STATUS_CHANGED");
            event.put("entityId", orderId);
            event.put("entityType", "ORDER");
            event.put("recipient", customerId);
            event.put("subject", "Order Status Updated");
            event.put("message", String.format("Your order #%s status changed from %s to %s", 
                orderId.substring(0, 8) + "...", oldStatus, newStatus));
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("metadata", Map.of("orderId", orderId, "oldStatus", oldStatus, "newStatus", newStatus));

            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "order.updated", event);
            log.info("📤 Published ORDER_STATUS_CHANGED event for order: {}", orderId);
        } catch (Exception e) {
            log.error("❌ Failed to publish order status changed event: {}", e.getMessage(), e);
        }
    }
}
