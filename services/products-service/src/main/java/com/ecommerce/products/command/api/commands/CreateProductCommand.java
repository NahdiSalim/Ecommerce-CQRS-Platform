package com.ecommerce.products.command.api.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

/**
 * Command to create a new product.
 * The @TargetAggregateIdentifier tells Axon which aggregate instance to route this command to.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductCommand {
    
    @TargetAggregateIdentifier
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer initialStock;
}
