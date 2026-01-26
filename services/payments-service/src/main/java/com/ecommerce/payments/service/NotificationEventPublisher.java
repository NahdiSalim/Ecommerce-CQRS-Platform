package com.ecommerce.payments.service;

import com.ecommerce.payments.config.RabbitMQConfig;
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

    public void publishPaymentCompleted(String paymentId, String orderId, String customerId, BigDecimal amount, String paymentMethod) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "PAYMENT_COMPLETED");
            event.put("entityId", paymentId);
            event.put("entityType", "PAYMENT");
            event.put("recipient", customerId);
            event.put("subject", "Payment Successful");
            event.put("message", String.format("Your payment of $%.2f has been processed successfully using %s. Order: #%s", 
                amount, paymentMethod, orderId.substring(0, 8) + "..."));
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("metadata", Map.of("paymentId", paymentId, "orderId", orderId, "amount", amount, "method", paymentMethod));

            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "payment.completed", event);
            log.info("📤 Published PAYMENT_COMPLETED event for payment: {}", paymentId);
        } catch (Exception e) {
            log.error("❌ Failed to publish payment completed event: {}", e.getMessage(), e);
        }
    }

    public void publishPaymentFailed(String paymentId, String orderId, String customerId, String reason) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "PAYMENT_FAILED");
            event.put("entityId", paymentId);
            event.put("entityType", "PAYMENT");
            event.put("recipient", customerId);
            event.put("subject", "Payment Failed");
            event.put("message", String.format("Payment for order #%s failed. Reason: %s", orderId.substring(0, 8) + "...", reason));
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("metadata", Map.of("paymentId", paymentId, "orderId", orderId, "reason", reason));

            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "payment.failed", event);
            log.info("📤 Published PAYMENT_FAILED event for payment: {}", paymentId);
        } catch (Exception e) {
            log.error("❌ Failed to publish payment failed event: {}", e.getMessage(), e);
        }
    }
}
