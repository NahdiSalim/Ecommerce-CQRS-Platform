package com.ecommerce.products.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStockCommand {
    
    @TargetAggregateIdentifier
    private String productId;
    private Integer newStock;
}
