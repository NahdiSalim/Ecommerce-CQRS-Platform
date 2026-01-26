package com.ecommerce.payments.projection;

import com.ecommerce.events.PaymentValidatedEvent;
import com.ecommerce.events.PaymentFailedEvent;
import com.ecommerce.payments.entity.Payment;
import com.ecommerce.payments.query.GetAllPaymentsQuery;
import com.ecommerce.payments.query.GetPaymentByIdQuery;
import com.ecommerce.payments.repository.PaymentRepository;
import com.ecommerce.payments.service.NotificationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * PaymentProjection - Handles events and builds the read model
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProjection {

    private final PaymentRepository paymentRepository;
    private final NotificationEventPublisher notificationPublisher;

    @EventHandler
    public void on(PaymentValidatedEvent event) {
        log.info("Projecting PaymentValidatedEvent for payment: {}", event.getPaymentId());
        
        Payment payment = new Payment();
        payment.setPaymentId(event.getPaymentId());
        payment.setOrderId(event.getOrderId());
        payment.setCustomerId("UNKNOWN"); // Will be updated by saga
        payment.setAmount(event.getAmount());
        payment.setPaymentMethod("CREDIT_CARD"); // Default
        payment.setStatus("COMPLETED");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setProcessedAt(LocalDateTime.now());
        
        paymentRepository.save(payment);
        
        // Publish notification event to RabbitMQ
        notificationPublisher.publishPaymentCompleted(
            event.getPaymentId(),
            event.getOrderId(),
            payment.getCustomerId(),
            event.getAmount(),
            payment.getPaymentMethod()
        );
    }

    @EventHandler
    public void on(PaymentFailedEvent event) {
        log.info("Projecting PaymentFailedEvent for payment: {}", event.getPaymentId());
        
        Payment payment = new Payment();
        payment.setPaymentId(event.getPaymentId());
        payment.setOrderId(event.getOrderId());
        payment.setStatus("FAILED");
        payment.setCreatedAt(LocalDateTime.now());
        
        paymentRepository.save(payment);
        
        // Publish notification event to RabbitMQ
        notificationPublisher.publishPaymentFailed(
            event.getPaymentId(),
            event.getOrderId(),
            "UNKNOWN",
            event.getReason()
        );
    }

    @QueryHandler
    public List<Payment> handle(GetAllPaymentsQuery query) {
        log.info("Handling GetAllPaymentsQuery");
        return paymentRepository.findAll();
    }

    @QueryHandler
    public Payment handle(GetPaymentByIdQuery query) {
        log.info("Handling GetPaymentByIdQuery for: {}", query.getPaymentId());
        return paymentRepository.findById(query.getPaymentId())
            .orElseThrow(() -> new RuntimeException("Payment not found: " + query.getPaymentId()));
    }
}
