package com.ecommerce.products.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Command to delete a product
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteProductCommand {
    
    @TargetAggregateIdentifier
    private String productId;
    
    private String reason; // Optional: deletion reason
}
