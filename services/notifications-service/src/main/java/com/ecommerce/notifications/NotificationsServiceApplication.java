package com.ecommerce.notifications;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Notifications Service - Handles sending notifications via various channels
 * Listens to events from other services via RabbitMQ
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NotificationsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationsServiceApplication.class, args);
    }
}
