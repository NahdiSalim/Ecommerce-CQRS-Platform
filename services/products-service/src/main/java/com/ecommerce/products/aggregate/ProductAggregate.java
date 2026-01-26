package com.ecommerce.products.aggregate;

import com.ecommerce.events.ProductCreatedEvent;
import com.ecommerce.events.ProductDeletedEvent;
import com.ecommerce.events.StockReservedEvent;
import com.ecommerce.products.command.CreateProductCommand;
import com.ecommerce.products.command.DeleteProductCommand;
import com.ecommerce.products.command.UpdateStockCommand;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate
@NoArgsConstructor
@Slf4j
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer availableStock;

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        log.info("Handling CreateProductCommand for: {}", command.getName());
        
        // Validate
        if (command.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (command.getAvailableStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        
        // Publish event
        ProductCreatedEvent event = new ProductCreatedEvent(
            command.getProductId(),
            command.getName(),
            command.getDescription(),
            command.getPrice(),
            command.getAvailableStock()
        );
        
        AggregateLifecycle.apply(event);
    }

    @CommandHandler
    public void handle(UpdateStockCommand command) {
        log.info("Handling UpdateStockCommand for product: {}", this.productId);
        
        if (command.getNewStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        
        int reservedQuantity = this.availableStock - command.getNewStock();
        
        // Publish event
        StockReservedEvent event = new StockReservedEvent(
            command.getProductId(),
            command.getNewStock(),
            reservedQuantity
        );
        
        AggregateLifecycle.apply(event);
    }

    @CommandHandler
    public void handle(DeleteProductCommand command) {
        log.info("Handling DeleteProductCommand for product: {}", this.productId);
        
        // Publish event
        ProductDeletedEvent event = new ProductDeletedEvent(
            command.getProductId(),
            this.name,
            command.getReason()
        );
        
        AggregateLifecycle.apply(event);
        
        // Mark aggregate for deletion (soft delete in event sourcing)
        AggregateLifecycle.markDeleted();
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        log.info("Applying ProductCreatedEvent for: {}", event.getName());
        this.productId = event.getProductId();
        this.name = event.getName();
        this.description = event.getDescription();
        this.price = event.getPrice();
        this.availableStock = event.getAvailableStock();
    }

    @EventSourcingHandler
    public void on(StockReservedEvent event) {
        log.info("Applying StockReservedEvent for product: {}", this.productId);
        this.availableStock = event.getNewStock();
    }

    @EventSourcingHandler
    public void on(ProductDeletedEvent event) {
        log.info("Applying ProductDeletedEvent for product: {}", this.productId);
        // Aggregate will be marked as deleted after this handler
    }
}
