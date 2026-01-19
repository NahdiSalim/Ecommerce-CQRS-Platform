package com.ecommerce.products.projection;

import com.ecommerce.events.ProductCreatedEvent;
import com.ecommerce.events.StockReservedEvent;
import com.ecommerce.products.entity.Product;
import com.ecommerce.products.query.GetAllProductsQuery;
import com.ecommerce.products.query.GetProductByIdQuery;
import com.ecommerce.products.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ProductProjection - Handles events and builds the read model
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProductProjection {

    private final ProductRepository productRepository;

    @EventHandler
    public void on(ProductCreatedEvent event) {
        log.info("Projecting ProductCreatedEvent for: {}", event.getName());
        
        Product product = new Product();
        product.setProductId(event.getProductId());
        product.setName(event.getName());
        product.setDescription(event.getDescription());
        product.setPrice(event.getPrice());
        product.setAvailableStock(event.getAvailableStock());
        
        productRepository.save(product);
    }

    @EventHandler
    public void on(StockReservedEvent event) {
        log.info("Projecting StockReservedEvent for product: {}", event.getProductId());
        
        productRepository.findById(event.getProductId()).ifPresent(product -> {
            product.setAvailableStock(event.getNewStock());
            productRepository.save(product);
        });
    }

    @QueryHandler
    public List<Product> handle(GetAllProductsQuery query) {
        log.info("Handling GetAllProductsQuery");
        return productRepository.findAll();
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        log.info("Handling GetProductByIdQuery for: {}", query.getProductId());
        return productRepository.findById(query.getProductId())
            .orElseThrow(() -> new RuntimeException("Product not found: " + query.getProductId()));
    }
}
