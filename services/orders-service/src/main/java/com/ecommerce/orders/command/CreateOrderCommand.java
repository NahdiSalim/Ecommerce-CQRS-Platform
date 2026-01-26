package com.ecommerce.orders.command;

import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Value
public class CreateOrderCommand {
    @TargetAggregateIdentifier
    String orderId;
    String customerId;
    String productId;
    String productName;
    Integer quantity;
    java.math.BigDecimal totalAmount;
}
