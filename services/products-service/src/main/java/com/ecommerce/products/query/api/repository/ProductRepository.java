package com.ecommerce.products.query.api.repository;

import com.ecommerce.products.query.api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for querying products from the read model.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
}
