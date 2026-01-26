package com.ecommerce.notifications.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Notification entity - stores all notifications sent
 */
@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String notificationId;

    @Column(nullable = false)
    private String type; // ORDER_CREATED, PAYMENT_COMPLETED, ORDER_STATUS_CHANGED, etc.

    @Column(nullable = false)
    private String recipient; // email, user ID, customer ID

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false)
    private String channel; // EMAIL, SMS, PUSH, IN_APP

    @Column(nullable = false)
    private String status; // PENDING, SENT, FAILED

    private String relatedEntityId; // order ID, payment ID, etc.

    private String relatedEntityType; // ORDER, PAYMENT, PRODUCT

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime sentAt;

    private String errorMessage;
}
