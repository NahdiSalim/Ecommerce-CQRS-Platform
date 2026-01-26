package com.ecommerce.products.service;

import com.ecommerce.products.dto.ProductRequest;
import com.ecommerce.products.entity.Product;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Resilient wrapper service for ProductService demonstrating Circuit Breaker pattern
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ResilientProductService {

    private final ProductService productService;

    @CircuitBreaker(name = "productsService", fallbackMethod = "getAllProductsFallback")
    @Retry(name = "productsService")
    @TimeLimiter(name = "productsService")
    public CompletableFuture<List<Product>> getAllProductsResilient() {
        log.info("Fetching all products with circuit breaker protection");
        return CompletableFuture.supplyAsync(() -> productService.getAllProducts());
    }

    @CircuitBreaker(name = "productsService", fallbackMethod = "getProductByIdFallback")
    public Product getProductByIdResilient(String id) {
        log.info("Fetching product {} with circuit breaker protection", id);
        return productService.getProductById(id);
    }

    @CircuitBreaker(name = "productsService", fallbackMethod = "createProductFallback")
    public Product createProductResilient(ProductRequest request) {
        log.info("Creating product with circuit breaker protection: {}", request.getName());
        return productService.createProduct(request);
    }

    // Fallback methods
    private CompletableFuture<List<Product>> getAllProductsFallback(Exception ex) {
        log.error("Circuit breaker activated for getAllProducts: {}", ex.getMessage());
        return CompletableFuture.completedFuture(List.of());
    }

    private Product getProductByIdFallback(String id, Exception ex) {
        log.error("Circuit breaker activated for getProductById {}: {}", id, ex.getMessage());
        throw new RuntimeException("Product service is temporarily unavailable. Please try again later.");
    }

    private Product createProductFallback(ProductRequest request, Exception ex) {
        log.error("Circuit breaker activated for createProduct: {}", ex.getMessage());
        throw new RuntimeException("Product service is temporarily unavailable. Cannot create product at this time.");
    }
}
