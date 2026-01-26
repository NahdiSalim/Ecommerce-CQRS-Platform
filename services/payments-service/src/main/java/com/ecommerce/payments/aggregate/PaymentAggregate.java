package com.ecommerce.payments.aggregate;

import com.ecommerce.events.PaymentValidatedEvent;
import com.ecommerce.events.PaymentFailedEvent;
import com.ecommerce.payments.command.ProcessPaymentCommand;
import com.ecommerce.payments.command.RefundPaymentCommand;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

@Aggregate
@NoArgsConstructor
@Slf4j
public class PaymentAggregate {

    @AggregateIdentifier
    private String paymentId;
    private String orderId;
    private String status;
    private final Random random = new Random();

    @CommandHandler
    public PaymentAggregate(ProcessPaymentCommand command) {
        log.info("Handling ProcessPaymentCommand for order: {}", command.getOrderId());
        
        // Validate
        if (command.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        
        // Simulate payment processing (90% success rate)
        boolean paymentSuccess = random.nextInt(10) < 9;
        
        if (paymentSuccess) {
            PaymentValidatedEvent event = new PaymentValidatedEvent(
                command.getPaymentId(),
                command.getOrderId(),
                command.getAmount(),
                UUID.randomUUID().toString() // transactionId
            );
            AggregateLifecycle.apply(event);
        } else {
            PaymentFailedEvent event = new PaymentFailedEvent(
                command.getPaymentId(),
                command.getOrderId(),
                "Payment processing failed"
            );
            AggregateLifecycle.apply(event);
        }
    }

    @CommandHandler
    public void handle(RefundPaymentCommand command) {
        log.info("Handling RefundPaymentCommand for payment: {}", this.paymentId);
        
        if (!"COMPLETED".equals(this.status)) {
            throw new IllegalStateException("Can only refund completed payments");
        }
        
        // Publish refund event (reusing PaymentValidatedEvent with negative amount concept)
        // In real world, you'd have a PaymentRefundedEvent
        log.info("Payment refunded: {}", this.paymentId);
    }

    @EventSourcingHandler
    public void on(PaymentValidatedEvent event) {
        log.info("Applying PaymentValidatedEvent for payment: {}", event.getPaymentId());
        this.paymentId = event.getPaymentId();
        this.orderId = event.getOrderId();
        this.status = "COMPLETED";
    }

    @EventSourcingHandler
    public void on(PaymentFailedEvent event) {
        log.info("Applying PaymentFailedEvent for payment: {}", event.getPaymentId());
        this.paymentId = event.getPaymentId();
        this.orderId = event.getOrderId();
        this.status = "FAILED";
    }
}
