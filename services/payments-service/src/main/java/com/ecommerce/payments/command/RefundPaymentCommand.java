package com.ecommerce.payments.command;

import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class RefundPaymentCommand {
    @TargetAggregateIdentifier
    String paymentId;
}
