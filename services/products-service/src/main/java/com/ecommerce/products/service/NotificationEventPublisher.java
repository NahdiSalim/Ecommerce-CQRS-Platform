package com.ecommerce.products.service;

import com.ecommerce.products.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to publish notification events to RabbitMQ
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Publish product created notification
     */
    public void publishProductCreated(String productId, String productName, String customInfo) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "PRODUCT_CREATED");
            event.put("entityId", productId);
            event.put("entityType", "PRODUCT");
            event.put("recipient", "admin"); // Default recipient
            event.put("subject", "New Product Added");
            event.put("message", String.format("Product '%s' has been created successfully. %s", productName, customInfo));
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("metadata", Map.of("productId", productId, "productName", productName));

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "product.created", // routing key
                event
            );

            log.info("📤 Published PRODUCT_CREATED event for: {}", productName);
        } catch (Exception e) {
            log.error("❌ Failed to publish product created event: {}", e.getMessage(), e);
        }
    }

    /**
     * Publish stock updated notification
     */
    public void publishStockUpdated(String productId, String productName, Integer newStock) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "PRODUCT_STOCK_UPDATED");
            event.put("entityId", productId);
            event.put("entityType", "PRODUCT");
            event.put("recipient", "admin");
            event.put("subject", "Product Stock Updated");
            event.put("message", String.format("Stock for '%s' has been updated to %d units", productName, newStock));
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("metadata", Map.of("productId", productId, "productName", productName, "newStock", newStock));

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "product.updated",
                event
            );

            log.info("📤 Published PRODUCT_STOCK_UPDATED event for: {}", productName);
        } catch (Exception e) {
            log.error("❌ Failed to publish stock updated event: {}", e.getMessage(), e);
        }
    }

    /**
     * Publish product deleted notification
     */
    public void publishProductDeleted(String productId, String productName, String reason) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "PRODUCT_DELETED");
            event.put("entityId", productId);
            event.put("entityType", "PRODUCT");
            event.put("recipient", "admin");
            event.put("subject", "Product Deleted");
            
            String message = String.format("Product '%s' has been deleted", productName);
            if (reason != null && !reason.isEmpty()) {
                message += String.format(". Reason: %s", reason);
            }
            
            event.put("message", message);
            event.put("timestamp", LocalDateTime.now().toString());
            
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("productId", productId);
            metadata.put("productName", productName);
            if (reason != null) {
                metadata.put("reason", reason);
            }
            event.put("metadata", metadata);

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "product.deleted", // routing key
                event
            );

            log.info("📤 Published PRODUCT_DELETED event for: {}", productName);
        } catch (Exception e) {
            log.error("❌ Failed to publish product deleted event: {}", e.getMessage(), e);
        }
    }
}
