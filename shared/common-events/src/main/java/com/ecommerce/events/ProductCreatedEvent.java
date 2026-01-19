package com.ecommerce.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Event published when a new product is created in the system.
 * This event is immutable and represents a fact that happened in the past.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreatedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer availableStock;
}
