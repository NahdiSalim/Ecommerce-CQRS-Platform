package com.ecommerce.payments;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Payments Service - Handles payment processing with CQRS and Event Sourcing.
 * Participates in order fulfillment saga by validating and processing payments.
 */
@SpringBootApplication
@EnableDiscoveryClient
@OpenAPIDefinition(
    info = @Info(
        title = "Payments Service API",
        version = "1.0",
        description = "Payment processing with CQRS and Event Sourcing"
    ),
    servers = {
        @Server(url = "http://localhost:8083", description = "Direct Access (Default for Swagger)"),
        @Server(url = "http://localhost:8080/api/payments", description = "API Gateway (Use Postman)")
    }
)
public class PaymentsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentsServiceApplication.class, args);
    }
}
