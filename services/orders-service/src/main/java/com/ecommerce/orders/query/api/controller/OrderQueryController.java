package com.ecommerce.orders.query.api.controller;

import com.ecommerce.orders.query.api.entity.Order;
import com.ecommerce.orders.query.api.queries.GetAllOrdersQuery;
import com.ecommerce.orders.query.api.queries.GetOrderByIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders - Queries", description = "Order read operations (CQRS Query Side)")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    @Operation(summary = "Get all orders", description = "Retrieves all orders from the read model")
    public CompletableFuture<List<Order>> getAllOrders() {
        return queryGateway.query(
            new GetAllOrdersQuery(),
            ResponseTypes.multipleInstancesOf(Order.class)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID", description = "Retrieves a specific order by its ID")
    public CompletableFuture<Order> getOrderById(@PathVariable String id) {
        return queryGateway.query(
            new GetOrderByIdQuery(id),
            ResponseTypes.instanceOf(Order.class)
        );
    }
}
