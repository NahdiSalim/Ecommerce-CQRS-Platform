package com.ecommerce.payments.controller;

import com.ecommerce.payments.command.ProcessPaymentCommand;
import com.ecommerce.payments.command.RefundPaymentCommand;
import com.ecommerce.payments.dto.OrderDTO;
import com.ecommerce.payments.dto.PaymentRequest;
import com.ecommerce.payments.entity.Payment;
import com.ecommerce.payments.query.GetAllPaymentsQuery;
import com.ecommerce.payments.query.GetPaymentByIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * CQRS Controller for Payments using Axon Framework
 */
@RestController
@RequestMapping("/cqrs/payments")
@RequiredArgsConstructor
@Tag(name = "Payments CQRS", description = "Payment operations using CQRS pattern")
@CrossOrigin(origins = "*")
public class PaymentCQRSController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final WebClient.Builder webClientBuilder;
    
    @Value("${orders.service.url}")
    private String ordersServiceUrl;

    @PostMapping
    @Operation(summary = "Process payment (CQRS)", description = "Process payment (simplified - no order verification)")
    public CompletableFuture<ResponseEntity<String>> processPayment(@RequestBody PaymentRequest request) {
        // Simplified: Process payment directly without order verification
        String paymentId = UUID.randomUUID().toString();

        ProcessPaymentCommand command = new ProcessPaymentCommand(
            paymentId,
            request.getOrderId(),
            request.getCustomerId(),
            request.getAmount(),
            request.getPaymentMethod()
        );

        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED).body(paymentId));
    }

    @GetMapping
    @Operation(summary = "Get all payments (CQRS)", description = "Query all payments")
    public CompletableFuture<ResponseEntity<List<Payment>>> getAllPayments() {
        return queryGateway.query(
            new GetAllPaymentsQuery(),
            ResponseTypes.multipleInstancesOf(Payment.class)
        ).thenApply(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID (CQRS)", description = "Query specific payment")
    public CompletableFuture<ResponseEntity<Payment>> getPaymentById(@PathVariable String id) {
        return queryGateway.query(
            new GetPaymentByIdQuery(id),
            ResponseTypes.instanceOf(Payment.class)
        ).thenApply(ResponseEntity::ok);
    }

    @PostMapping("/{id}/refund")
    @Operation(summary = "Refund payment (CQRS)", description = "Refund a completed payment")
    public CompletableFuture<ResponseEntity<String>> refundPayment(@PathVariable String id) {
        RefundPaymentCommand command = new RefundPaymentCommand(id);
        
        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.ok("Payment refunded"));
    }
}
