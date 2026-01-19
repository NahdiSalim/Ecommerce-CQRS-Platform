package com.ecommerce.products.query.api.projection;

import com.ecommerce.events.ProductCreatedEvent;
import com.ecommerce.events.StockReservedEvent;
import com.ecommerce.products.query.api.entity.Product;
import com.ecommerce.products.query.api.queries.GetAllProductsQuery;
import com.ecommerce.products.query.api.queries.GetProductByIdQuery;
import com.ecommerce.products.query.api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Product Projection - The "read model" in CQRS.
 * Listens to events and updates the query database (MySQL).
 * Handles queries for reading product data.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProductProjection {

    private final ProductRepository productRepository;

    /**
     * Event Handler - Updates the read model when events occur.
     * This is eventual consistency - the read model is updated asynchronously.
     */
    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Handling ProductCreatedEvent for product: {}", event.getProductId());
        
        Product product = new Product();
        product.setProductId(event.getProductId());
        product.setName(event.getName());
        product.setDescription(event.getDescription());
        product.setPrice(event.getPrice());
        product.setAvailableStock(event.getInitialStock());
        
        productRepository.save(product);
    }

    @EventHandler
    public void on(StockReservedEvent event) {
        log.info("Handling StockReservedEvent for product: {}", event.getProductId());
        
        productRepository.findById(event.getProductId()).ifPresent(product -> {
            product.setAvailableStock(product.getAvailableStock() - event.getQuantity());
            productRepository.save(product);
        });
    }

    /**
     * Query Handlers - Respond to queries from the REST API.
     */
    @QueryHandler
    public List<Product> handle(GetAllProductsQuery query) {
        return productRepository.findAll();
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        return productRepository.findById(query.getProductId())
            .orElseThrow(() -> new RuntimeException("Product not found: " + query.getProductId()));
    }
}
