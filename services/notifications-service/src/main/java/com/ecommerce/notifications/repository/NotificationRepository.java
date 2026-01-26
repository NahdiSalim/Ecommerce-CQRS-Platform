package com.ecommerce.notifications.repository;

import com.ecommerce.notifications.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {
    
    List<Notification> findByRecipient(String recipient);
    
    List<Notification> findByRelatedEntityIdAndRelatedEntityType(String entityId, String entityType);
    
    List<Notification> findByStatus(String status);
    
    List<Notification> findByTypeOrderByCreatedAtDesc(String type);
}
