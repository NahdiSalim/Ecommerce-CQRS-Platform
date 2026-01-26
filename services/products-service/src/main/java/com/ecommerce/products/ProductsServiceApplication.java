package com.ecommerce.products;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Products Service - Manages product catalog with CQRS and Event Sourcing.
 * Commands: CreateProduct, UpdateStock, etc.
 * Queries: GetAllProducts, GetProductById, etc.
 */
@SpringBootApplication
@EnableDiscoveryClient
@OpenAPIDefinition(
    info = @Info(
        title = "Products Service API",
        version = "1.0",
        description = "Product catalog management with CQRS and Event Sourcing"
    ),
    servers = {
        @Server(url = "http://localhost:8081", description = "Direct Access (Default for Swagger)"),
        @Server(url = "http://localhost:8080/api/products", description = "API Gateway (Use Postman)")
    }
)
public class ProductsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductsServiceApplication.class, args);
    }
}
