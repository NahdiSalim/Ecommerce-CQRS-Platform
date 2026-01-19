package com.ecommerce.products.query.api.queries;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Query to get a product by ID.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetProductByIdQuery {
    private String productId;
}
