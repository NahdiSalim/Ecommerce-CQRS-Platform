package com.ecommerce.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Event published when payment is successfully validated.
 * Allows the order saga to proceed to the next step.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentValidatedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String paymentId;
    private String orderId;
    private BigDecimal amount;
    private String transactionId;
}
