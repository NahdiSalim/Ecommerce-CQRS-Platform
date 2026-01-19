package com.ecommerce.products.command.api.controller;

import com.ecommerce.products.command.api.commands.CreateProductCommand;
import com.ecommerce.products.command.api.dto.CreateProductRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for Product Commands (Write Operations).
 * Uses Axon CommandGateway to dispatch commands.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products - Commands", description = "Product write operations (CQRS Command Side)")
public class ProductCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new product in the catalog using CQRS command")
    public CompletableFuture<ResponseEntity<String>> createProduct(@RequestBody CreateProductRequest request) {
        String productId = UUID.randomUUID().toString();
        
        CreateProductCommand command = new CreateProductCommand(
            productId,
            request.getName(),
            request.getDescription(),
            request.getPrice(),
            request.getInitialStock()
        );

        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED).body(productId))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error: " + ex.getMessage()));
    }
}
