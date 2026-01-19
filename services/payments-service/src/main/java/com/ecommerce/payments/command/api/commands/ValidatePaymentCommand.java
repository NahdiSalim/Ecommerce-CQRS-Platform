package com.ecommerce.payments.command.api.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidatePaymentCommand {
    
    @TargetAggregateIdentifier
    private String paymentId;
    private String orderId;
    private BigDecimal amount;
}
