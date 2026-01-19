package com.ecommerce.products.command.api.aggregate;

import com.ecommerce.events.ProductCreatedEvent;
import com.ecommerce.events.StockReservedEvent;
import com.ecommerce.products.command.api.commands.CreateProductCommand;
import com.ecommerce.products.command.api.commands.ReserveStockCommand;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

/**
 * Product Aggregate - The "write model" in CQRS.
 * This is the single source of truth for product state changes.
 * All business logic and validation happens here.
 * 
 * In Event Sourcing, aggregates are reconstructed from their event history.
 */
@Aggregate
@NoArgsConstructor
public class ProductAggregate {

    @AggregateIdentifier
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer availableStock;

    /**
     * Command Handler - Validates business rules and emits events.
     * This doesn't change state directly - the EventSourcingHandler does that.
     */
    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        // Business validation
        if (command.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (command.getInitialStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        // Emit event
        ProductCreatedEvent event = new ProductCreatedEvent(
            command.getProductId(),
            command.getName(),
            command.getDescription(),
            command.getPrice(),
            command.getInitialStock()
        );
        AggregateLifecycle.apply(event);
    }

    /**
     * Event Sourcing Handler - Rebuilds aggregate state from events.
     * This is called when:
     * 1. An event is applied (after command)
     * 2. The aggregate is being reconstructed from event store
     */
    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.productId = event.getProductId();
        this.name = event.getName();
        this.description = event.getDescription();
        this.price = event.getPrice();
        this.availableStock = event.getInitialStock();
    }

    @CommandHandler
    public void handle(ReserveStockCommand command) {
        if (this.availableStock < command.getQuantity()) {
            throw new IllegalStateException("Insufficient stock available");
        }

        StockReservedEvent event = new StockReservedEvent(
            command.getProductId(),
            command.getOrderId(),
            command.getQuantity()
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(StockReservedEvent event) {
        this.availableStock -= event.getQuantity();
    }
}
