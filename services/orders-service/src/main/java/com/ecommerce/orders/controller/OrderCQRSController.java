package com.ecommerce.orders.controller;

import com.ecommerce.orders.command.CreateOrderCommand;
import com.ecommerce.orders.command.UpdateOrderStatusCommand;
import com.ecommerce.orders.dto.OrderRequest;
import com.ecommerce.orders.dto.ProductDTO;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.query.GetAllOrdersQuery;
import com.ecommerce.orders.query.GetOrderByIdQuery;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * CQRS Controller for Orders using Axon Framework
 */
@RestController
@RequestMapping("/cqrs/orders")
@RequiredArgsConstructor
@Tag(name = "Orders CQRS", description = "Order operations using CQRS pattern")
@CrossOrigin(origins = "*")
public class OrderCQRSController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final WebClient.Builder webClientBuilder;
    
    @Value("${products.service.url}")
    private String productsServiceUrl;

    @PostMapping
    @Operation(summary = "Create order (CQRS)", description = "Create order with product verification")
    public CompletableFuture<ResponseEntity<String>> createOrder(@RequestBody OrderRequest request) {
        // Call Products Service to verify and get details
        ProductDTO product = webClientBuilder.build()
            .get()
            .uri(productsServiceUrl + "/products/" + request.getProductId())
            .retrieve()
            .bodyToMono(ProductDTO.class)
            .block();

        if (product == null) {
            return CompletableFuture.completedFuture(
                ResponseEntity.badRequest().body("Product not found")
            );
        }

        if (product.getAvailableStock() < request.getQuantity()) {
            return CompletableFuture.completedFuture(
                ResponseEntity.badRequest().body("Insufficient stock")
            );
        }

        String orderId = UUID.randomUUID().toString();
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        CreateOrderCommand command = new CreateOrderCommand(
            orderId,
            request.getCustomerId(),
            request.getProductId(),
            product.getName(),
            request.getQuantity(),
            totalAmount
        );

        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.status(HttpStatus.CREATED).body(orderId));
    }

    @GetMapping
    @Operation(summary = "Get all orders (CQRS)", description = "Query all orders")
    public CompletableFuture<ResponseEntity<List<Order>>> getAllOrders() {
        return queryGateway.query(
            new GetAllOrdersQuery(),
            ResponseTypes.multipleInstancesOf(Order.class)
        ).thenApply(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID (CQRS)", description = "Query specific order")
    public CompletableFuture<ResponseEntity<Order>> getOrderById(@PathVariable String id) {
        return queryGateway.query(
            new GetOrderByIdQuery(id),
            ResponseTypes.instanceOf(Order.class)
        ).thenApply(ResponseEntity::ok);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status (CQRS)", description = "Change order status")
    public CompletableFuture<ResponseEntity<String>> updateStatus(
            @PathVariable String id,
            @RequestParam String status) {
        
        UpdateOrderStatusCommand command = new UpdateOrderStatusCommand(id, status);
        
        return commandGateway.send(command)
            .thenApply(result -> ResponseEntity.ok("Status updated"));
    }
}
