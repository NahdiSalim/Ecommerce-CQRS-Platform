package com.ecommerce.products.query.api.controller;

import com.ecommerce.products.query.api.entity.Product;
import com.ecommerce.products.query.api.queries.GetAllProductsQuery;
import com.ecommerce.products.query.api.queries.GetProductByIdQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for Product Queries (Read Operations).
 * Uses Axon QueryGateway to dispatch queries.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products - Queries", description = "Product read operations (CQRS Query Side)")
public class ProductQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves all products from the read model")
    public CompletableFuture<List<Product>> getAllProducts() {
        return queryGateway.query(
            new GetAllProductsQuery(),
            ResponseTypes.multipleInstancesOf(Product.class)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a specific product by its ID")
    public CompletableFuture<Product> getProductById(@PathVariable String id) {
        return queryGateway.query(
            new GetProductByIdQuery(id),
            ResponseTypes.instanceOf(Product.class)
        );
    }
}
