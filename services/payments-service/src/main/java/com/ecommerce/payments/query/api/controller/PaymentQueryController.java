package com.ecommerce.payments.query.api.controller;

import com.ecommerce.payments.query.api.entity.Payment;
import com.ecommerce.payments.query.api.queries.GetAllPaymentsQuery;
import com.ecommerce.payments.query.api.queries.GetPaymentByIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payments - Queries", description = "Payment read operations (CQRS Query Side)")
public class PaymentQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    @Operation(summary = "Get all payments", description = "Retrieves all payments from the read model")
    public CompletableFuture<List<Payment>> getAllPayments() {
        return queryGateway.query(
            new GetAllPaymentsQuery(),
            ResponseTypes.multipleInstancesOf(Payment.class)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID", description = "Retrieves a specific payment by its ID")
    public CompletableFuture<Payment> getPaymentById(@PathVariable String id) {
        return queryGateway.query(
            new GetPaymentByIdQuery(id),
            ResponseTypes.instanceOf(Payment.class)
        );
    }
}
