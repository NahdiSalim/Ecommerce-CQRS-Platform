package com.ecommerce.orders.aggregate;

import com.ecommerce.events.OrderCreatedEvent;
import com.ecommerce.events.OrderStatusUpdatedEvent;
import com.ecommerce.orders.command.CreateOrderCommand;
import com.ecommerce.orders.command.UpdateOrderStatusCommand;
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
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;
    private String customerId;
    private String productId;
    private String status;

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        log.info("Handling CreateOrderCommand for customer: {}", command.getCustomerId());
        
        // Validate
        if (command.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (command.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero");
        }
        
        // Publish event
        OrderCreatedEvent event = new OrderCreatedEvent(
            command.getOrderId(),
            command.getCustomerId(),
            command.getProductId(),
            command.getProductName(),
            command.getQuantity(),
            command.getTotalAmount()
        );
        
        AggregateLifecycle.apply(event);
    }

    @CommandHandler
    public void handle(UpdateOrderStatusCommand command) {
        log.info("Handling UpdateOrderStatusCommand for order: {}", this.orderId);
        
        // Publish event
        OrderStatusUpdatedEvent event = new OrderStatusUpdatedEvent(
            command.getOrderId(),
            this.status,
            command.getStatus(),
            "Status updated via command"
        );
        
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        log.info("Applying OrderCreatedEvent for order: {}", event.getOrderId());
        this.orderId = event.getOrderId();
        this.customerId = event.getCustomerId();
        this.productId = event.getProductId();
        this.status = "PENDING";
    }

    @EventSourcingHandler
    public void on(OrderStatusUpdatedEvent event) {
        log.info("Applying OrderStatusUpdatedEvent for order: {}", this.orderId);
        this.status = event.getNewStatus();
    }
}
