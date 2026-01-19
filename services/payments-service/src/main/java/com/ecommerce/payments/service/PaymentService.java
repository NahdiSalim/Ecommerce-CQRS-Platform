package com.ecommerce.payments.service;

import com.ecommerce.payments.dto.OrderDTO;
import com.ecommerce.payments.dto.PaymentRequest;
import com.ecommerce.payments.entity.Payment;
import com.ecommerce.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final WebClient.Builder webClientBuilder;
    private final Random random = new Random();
    
    @Value("${orders.service.url}")
    private String ordersServiceUrl;

    public Payment processPayment(PaymentRequest request) {
        // Verify order exists by calling Orders Service
        log.info("Verifying order: {}", request.getOrderId());
        
        OrderDTO order = webClientBuilder.build()
            .get()
            .uri(ordersServiceUrl + "/orders/" + request.getOrderId())
            .retrieve()
            .bodyToMono(OrderDTO.class)
            .block();

        if (order == null) {
            throw new RuntimeException("Order not found: " + request.getOrderId());
        }

        // Verify order amount matches payment amount
        if (!order.getTotalAmount().equals(request.getAmount())) {
            throw new RuntimeException("Payment amount mismatch. Expected: " + order.getTotalAmount());
        }

        // Check if payment already exists for this order
        paymentRepository.findByOrderId(request.getOrderId())
            .ifPresent(existing -> {
                throw new RuntimeException("Payment already exists for order: " + request.getOrderId());
            });

        // Simulate payment processing
        boolean paymentSuccess = simulatePaymentProcessing();

        // Create payment record
        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setOrderId(request.getOrderId());
        payment.setCustomerId(request.getCustomerId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(paymentSuccess ? "COMPLETED" : "FAILED");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setProcessedAt(LocalDateTime.now());

        log.info("Payment {}: {} for order: {}", 
            paymentSuccess ? "succeeded" : "failed", 
            payment.getPaymentId(), 
            request.getOrderId());
        
        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(String id) {
        return paymentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Payment not found: " + id));
    }

    public Payment getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }

    public List<Payment> getPaymentsByCustomer(String customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }

    public Payment refundPayment(String id) {
        Payment payment = getPaymentById(id);
        
        if (!"COMPLETED".equals(payment.getStatus())) {
            throw new RuntimeException("Can only refund completed payments");
        }

        payment.setStatus("REFUNDED");
        log.info("Payment refunded: {}", payment.getPaymentId());
        
        return paymentRepository.save(payment);
    }

    /**
     * Simulates payment processing with 90% success rate
     */
    private boolean simulatePaymentProcessing() {
        try {
            Thread.sleep(1000); // Simulate processing time
            return random.nextInt(10) < 9; // 90% success rate
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
