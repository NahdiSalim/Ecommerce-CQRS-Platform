package com.ecommerce.products.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductCommand {
    
    @TargetAggregateIdentifier
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer availableStock;
}
