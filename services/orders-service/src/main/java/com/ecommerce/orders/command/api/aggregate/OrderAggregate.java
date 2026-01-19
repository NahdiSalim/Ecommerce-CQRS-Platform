package com.ecommerce.orders.command.api.aggregate;

import com.ecommerce.events.OrderCreatedEvent;
import com.ecommerce.events.OrderStatusUpdatedEvent;
import com.ecommerce.orders.command.api.commands.CreateOrderCommand;
import com.ecommerce.orders.command.api.commands.UpdateOrderStatusCommand;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

/**
 * Order Aggregate - Manages order state and business logic.
 * Coordinates with other services through events in a saga pattern.
 */
@Aggregate
@NoArgsConstructor
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private String productId;
    private Integer quantity;
    private BigDecimal totalAmount;
    private String status;

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (command.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be positive");
        }

        OrderCreatedEvent event = new OrderCreatedEvent(
            command.getOrderId(),
            command.getCustomerId(),
            command.getProductId(),
            command.getQuantity(),
            command.getTotalAmount()
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.orderId = event.getOrderId();
        this.customerId = event.getCustomerId();
        this.productId = event.getProductId();
        this.quantity = event.getQuantity();
        this.totalAmount = event.getTotalAmount();
        this.status = "PENDING";
    }

    @CommandHandler
    public void handle(UpdateOrderStatusCommand command) {
        String oldStatus = this.status;
        
        OrderStatusUpdatedEvent event = new OrderStatusUpdatedEvent(
            command.getOrderId(),
            oldStatus,
            command.getNewStatus(),
            command.getReason()
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(OrderStatusUpdatedEvent event) {
        this.status = event.getNewStatus();
    }
}
