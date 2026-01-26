package com.ecommerce.notifications.service;

import com.ecommerce.notifications.dto.NotificationEvent;
import com.ecommerce.notifications.entity.Notification;
import com.ecommerce.notifications.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification Service - Handles notification creation and delivery
 * Listens to RabbitMQ queues for events from other services
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Listen to order notification queue
     */
    @RabbitListener(queues = "${rabbitmq.queues.order-notifications}")
    public void handleOrderNotification(NotificationEvent event) {
        log.info("📧 Received order notification: {}", event.getEventType());
        createAndSendNotification(event, "ORDER");
    }

    /**
     * Listen to payment notification queue
     */
    @RabbitListener(queues = "${rabbitmq.queues.payment-notifications}")
    public void handlePaymentNotification(NotificationEvent event) {
        log.info("📧 Received payment notification: {}", event.getEventType());
        createAndSendNotification(event, "PAYMENT");
    }

    /**
     * Listen to product notification queue
     */
    @RabbitListener(queues = "${rabbitmq.queues.product-notifications}")
    public void handleProductNotification(NotificationEvent event) {
        log.info("📧 Received product notification: {}", event.getEventType());
        createAndSendNotification(event, "PRODUCT");
    }

    /**
     * Create and send notification
     */
    private void createAndSendNotification(NotificationEvent event, String entityType) {
        try {
            Notification notification = new Notification();
            notification.setType(event.getEventType());
            notification.setRecipient(event.getRecipient());
            notification.setSubject(event.getSubject());
            notification.setMessage(event.getMessage());
            notification.setChannel("IN_APP"); // Default channel
            notification.setRelatedEntityId(event.getEntityId());
            notification.setRelatedEntityType(entityType);
            notification.setCreatedAt(LocalDateTime.now());
            
            // Simulate sending notification
            boolean sent = sendNotification(notification);
            
            if (sent) {
                notification.setStatus("SENT");
                notification.setSentAt(LocalDateTime.now());
                log.info("✅ Notification sent successfully: {}", notification.getSubject());
            } else {
                notification.setStatus("FAILED");
                notification.setErrorMessage("Failed to send notification");
                log.error("❌ Failed to send notification: {}", notification.getSubject());
            }
            
            notificationRepository.save(notification);
            
        } catch (Exception e) {
            log.error("Error processing notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Simulate sending notification (replace with actual email/SMS/push service)
     */
    private boolean sendNotification(Notification notification) {
        // TODO: Integrate with actual notification service (SendGrid, Twilio, FCM, etc.)
        // For now, just simulate success
        log.info("🔔 Sending notification to {}: {}", notification.getRecipient(), notification.getSubject());
        return true;
    }

    /**
     * Get all notifications
     */
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    /**
     * Get notifications by recipient
     */
    public List<Notification> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findByRecipient(recipient);
    }

    /**
     * Get notifications by type
     */
    public List<Notification> getNotificationsByType(String type) {
        return notificationRepository.findByTypeOrderByCreatedAtDesc(type);
    }
}
