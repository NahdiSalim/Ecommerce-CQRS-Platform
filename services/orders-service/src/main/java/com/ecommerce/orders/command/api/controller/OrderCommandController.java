package com.ecommerce.orders.command.api.controller;

import com.ecommerce.orders.command.api.commands.CreateOrderCommand;
import com.ecommerce.orders.command.api.dto.CreateOrderRequest;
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
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders - Commands", description = "Order write operations (CQRS Command Side)")
public class OrderCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates a new order and initiates the order fulfillment saga")
    public CompletableFuture<ResponseEntity<String>> createOrder(@RequestBody CreateOrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        
        CreateOrderCommand command = new CreateOrderCommand(
            orderId,
            request.getCustomerId(),
            request.getProductId(),
            request.getQuantity(),
            request.getTotalAmount()
        );

        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED).body(orderId))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error: " + ex.getMessage()));
    }
}
