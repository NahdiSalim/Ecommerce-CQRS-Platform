package com.ecommerce.payments.query.api.projection;

import com.ecommerce.events.PaymentValidatedEvent;
import com.ecommerce.payments.query.api.entity.Payment;
import com.ecommerce.payments.query.api.queries.GetAllPaymentsQuery;
import com.ecommerce.payments.query.api.queries.GetPaymentByIdQuery;
import com.ecommerce.payments.query.api.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProjection {

    private final PaymentRepository paymentRepository;

    @EventHandler
    public void on(PaymentValidatedEvent event) {
        log.info("Handling PaymentValidatedEvent for payment: {}", event.getPaymentId());
        
        Payment payment = new Payment();
        payment.setPaymentId(event.getPaymentId());
        payment.setOrderId(event.getOrderId());
        payment.setAmount(event.getAmount());
        payment.setTransactionId(event.getTransactionId());
        payment.setStatus("VALIDATED");
        
        paymentRepository.save(payment);
    }

    @QueryHandler
    public List<Payment> handle(GetAllPaymentsQuery query) {
        return paymentRepository.findAll();
    }

    @QueryHandler
    public Payment handle(GetPaymentByIdQuery query) {
        return paymentRepository.findById(query.getPaymentId())
            .orElseThrow(() -> new RuntimeException("Payment not found: " + query.getPaymentId()));
    }
}
