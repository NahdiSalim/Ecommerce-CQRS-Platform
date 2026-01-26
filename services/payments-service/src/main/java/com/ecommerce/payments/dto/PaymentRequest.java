package com.ecommerce.payments.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    private String orderId;
    private String customerId;
    private BigDecimal amount;
    private String paymentMethod; // CREDIT_CARD, PAYPAL, BANK_TRANSFER
}
