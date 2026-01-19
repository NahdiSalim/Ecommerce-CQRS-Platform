package com.ecommerce.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event published when payment validation fails.
 * Triggers compensating transactions in the saga (e.g., release stock).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFailedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String paymentId;
    private String orderId;
    private String reason;
}
