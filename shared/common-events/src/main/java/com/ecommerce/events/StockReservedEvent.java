package com.ecommerce.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event published when stock is reserved for an order.
 * Used in the saga pattern to ensure consistency across services.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockReservedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String productId;
    private Integer newStock;
    private Integer reservedQuantity;
}
