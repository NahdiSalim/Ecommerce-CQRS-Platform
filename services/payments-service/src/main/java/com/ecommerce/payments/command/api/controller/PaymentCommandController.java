package com.ecommerce.payments.command.api.controller;

import com.ecommerce.payments.command.api.commands.ValidatePaymentCommand;
import com.ecommerce.payments.command.api.dto.ValidatePaymentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payments - Commands", description = "Payment write operations (CQRS Command Side)")
public class PaymentCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/validate")
    @Operation(summary = "Validate payment", description = "Validates a payment for an order")
    public CompletableFuture<ResponseEntity<String>> validatePayment(@RequestBody ValidatePaymentRequest request) {
        String paymentId = UUID.randomUUID().toString();
        
        ValidatePaymentCommand command = new ValidatePaymentCommand(
            paymentId,
            request.getOrderId(),
            request.getAmount()
        );

        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED).body(paymentId))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error: " + ex.getMessage()));
    }
}
