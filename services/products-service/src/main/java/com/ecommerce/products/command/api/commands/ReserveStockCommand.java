package com.ecommerce.products.command.api.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Command to reserve stock for an order.
 * Used in the order fulfillment saga.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveStockCommand {
    
    @TargetAggregateIdentifier
    private String productId;
    private String orderId;
    private Integer quantity;
}
