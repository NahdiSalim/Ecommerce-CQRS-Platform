package com.ecommerce.products.query.api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Product Entity - Read model stored in MySQL.
 * This is optimized for queries, separate from the write model (Aggregate).
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    @Id
    private String productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer availableStock;
}
