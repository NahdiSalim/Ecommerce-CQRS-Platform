package com.ecommerce.payments.command.api.aggregate;

import com.ecommerce.events.PaymentValidatedEvent;
import com.ecommerce.payments.command.api.commands.ValidatePaymentCommand;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

/**
 * Payment Aggregate - Manages payment validation and processing.
 */
@Aggregate
@NoArgsConstructor
public class PaymentAggregate {

    @AggregateIdentifier
    private String paymentId;
    private String orderId;
    private BigDecimal amount;
    private String status;

    @CommandHandler
    public PaymentAggregate(ValidatePaymentCommand command) {
        if (command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }

        // Simulate payment validation (in real system, would integrate with payment gateway)
        String transactionId = "TXN-" + System.currentTimeMillis();

        PaymentValidatedEvent event = new PaymentValidatedEvent(
            command.getPaymentId(),
            command.getOrderId(),
            command.getAmount(),
            transactionId
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(PaymentValidatedEvent event) {
        this.paymentId = event.getPaymentId();
        this.orderId = event.getOrderId();
        this.amount = event.getAmount();
        this.status = "VALIDATED";
    }
}
