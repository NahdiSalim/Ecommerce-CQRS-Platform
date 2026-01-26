package com.ecommerce.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event emitted when a product is deleted
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDeletedEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String productId;
    private String name;
    private String reason; // Optional: why was it deleted
}
