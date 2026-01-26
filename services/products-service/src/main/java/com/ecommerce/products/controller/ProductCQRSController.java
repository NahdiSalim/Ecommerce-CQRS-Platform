package com.ecommerce.products.controller;

import com.ecommerce.products.command.CreateProductCommand;
import com.ecommerce.products.command.DeleteProductCommand;
import com.ecommerce.products.command.UpdateStockCommand;
import com.ecommerce.products.dto.ProductRequest;
import com.ecommerce.products.entity.Product;
import com.ecommerce.products.query.GetAllProductsQuery;
import com.ecommerce.products.query.GetProductByIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * CQRS Controller using Axon Framework's CommandGateway and QueryGateway
 */
@RestController
@RequestMapping("/cqrs/products")
@RequiredArgsConstructor
@Tag(name = "Products CQRS", description = "Product operations using CQRS pattern")
@CrossOrigin(origins = "*")
public class ProductCQRSController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    @PostMapping
    @Operation(summary = "Create product (CQRS)", description = "Create a new product using Command pattern")
    public CompletableFuture<ResponseEntity<String>> createProduct(@RequestBody ProductRequest request) {
        String productId = UUID.randomUUID().toString();
        
        CreateProductCommand command = new CreateProductCommand(
            productId,
            request.getName(),
            request.getDescription(),
            request.getPrice(),
            request.getAvailableStock()
        );
        
        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED).body(productId));
    }

    @GetMapping
    @Operation(summary = "Get all products (CQRS)", description = "Retrieve all products using Query pattern")
    public CompletableFuture<ResponseEntity<List<Product>>> getAllProducts() {
        return queryGateway.query(
            new GetAllProductsQuery(),
            ResponseTypes.multipleInstancesOf(Product.class)
        ).thenApply(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID (CQRS)", description = "Retrieve a product using Query pattern")
    public CompletableFuture<ResponseEntity<Product>> getProductById(@PathVariable String id) {
        return queryGateway.query(
            new GetProductByIdQuery(id),
            ResponseTypes.instanceOf(Product.class)
        ).thenApply(ResponseEntity::ok);
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Update stock (CQRS)", description = "Update product stock using Command pattern")
    public CompletableFuture<ResponseEntity<String>> updateStock(
            @PathVariable String id,
            @RequestParam Integer newStock) {
        
        UpdateStockCommand command = new UpdateStockCommand(id, newStock);
        
        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.ok("Stock updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product (CQRS)", description = "Delete a product using Command pattern")
    public CompletableFuture<ResponseEntity<String>> deleteProduct(
            @PathVariable String id,
            @RequestParam(required = false) String reason) {
        
        DeleteProductCommand command = new DeleteProductCommand(id, reason);
        
        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.ok("Product deleted"))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error deleting product: " + ex.getMessage()));
    }
}
