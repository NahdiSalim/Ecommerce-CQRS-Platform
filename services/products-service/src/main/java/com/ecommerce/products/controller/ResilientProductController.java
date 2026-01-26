package com.ecommerce.products.controller;

import com.ecommerce.products.dto.ProductRequest;
import com.ecommerce.products.entity.Product;
import com.ecommerce.products.service.ResilientProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller demonstrating Circuit Breaker pattern with Resilience4j
 */
@RestController
@RequestMapping("/resilient/products")
@RequiredArgsConstructor
@Tag(name = "Resilient Products", description = "Product operations with Circuit Breaker protection")
@CrossOrigin(origins = "*")
public class ResilientProductController {

    private final ResilientProductService resilientProductService;

    @GetMapping
    @Operation(summary = "Get all products (with Circuit Breaker)", 
               description = "Retrieve all products with fault tolerance and fallback")
    public CompletableFuture<ResponseEntity<List<Product>>> getAllProducts() {
        return resilientProductService.getAllProductsResilient()
                .thenApply(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID (with Circuit Breaker)", 
               description = "Retrieve a product by ID with fault tolerance")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        return ResponseEntity.ok(resilientProductService.getProductByIdResilient(id));
    }

    @PostMapping
    @Operation(summary = "Create product (with Circuit Breaker)", 
               description = "Create a new product with fault tolerance")
    public ResponseEntity<Product> createProduct(@RequestBody ProductRequest request) {
        Product product = resilientProductService.createProductResilient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }
}
