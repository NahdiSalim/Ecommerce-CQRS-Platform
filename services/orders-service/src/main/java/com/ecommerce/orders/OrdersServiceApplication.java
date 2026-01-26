package com.ecommerce.orders;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Orders Service - Manages order lifecycle with CQRS, Event Sourcing, and Sagas.
 * Orchestrates the order fulfillment process across multiple services.
 */
@SpringBootApplication
@EnableDiscoveryClient
@OpenAPIDefinition(
    info = @Info(
        title = "Orders Service API",
        version = "1.0",
        description = "Order management with CQRS, Event Sourcing, and Saga orchestration"
    ),
    servers = {
        @Server(url = "http://localhost:8082", description = "Direct Access (Default for Swagger)"),
        @Server(url = "http://localhost:8080/api/orders", description = "API Gateway (Use Postman)")
    }
)
public class OrdersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersServiceApplication.class, args);
    }
}
