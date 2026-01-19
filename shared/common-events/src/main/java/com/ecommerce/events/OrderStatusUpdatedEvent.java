package com.ecommerce.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event published when order status changes.
 * Status can be: PENDING, CONFIRMED, CANCELLED, SHIPPED, DELIVERED
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusUpdatedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String orderId;
    private String oldStatus;
    private String newStatus;
    private String reason;
}
