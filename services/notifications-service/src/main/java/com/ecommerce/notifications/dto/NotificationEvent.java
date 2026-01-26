package com.ecommerce.notifications.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Generic notification event DTO received from RabbitMQ
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent implements Serializable {
    
    private String eventType; // ORDER_CREATED, PAYMENT_COMPLETED, etc.
    private String entityId;   // order ID, payment ID, etc.
    private String entityType; // ORDER, PAYMENT, PRODUCT
    private String recipient;  // customer ID, email, etc.
    private String subject;
    private String message;
    private LocalDateTime timestamp;
    private Object metadata;   // Additional data
}
