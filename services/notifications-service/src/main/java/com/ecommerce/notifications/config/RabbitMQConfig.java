package com.ecommerce.notifications.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ Configuration for Notifications Service
 * Sets up queues, exchanges, and bindings for event-driven notifications
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queues.order-notifications}")
    private String orderQueue;

    @Value("${rabbitmq.queues.payment-notifications}")
    private String paymentQueue;

    @Value("${rabbitmq.queues.product-notifications}")
    private String productQueue;

    @Value("${rabbitmq.exchanges.ecommerce}")
    private String exchange;

    // Queues
    @Bean
    public Queue orderNotificationQueue() {
        return new Queue(orderQueue, true); // durable
    }

    @Bean
    public Queue paymentNotificationQueue() {
        return new Queue(paymentQueue, true);
    }

    @Bean
    public Queue productNotificationQueue() {
        return new Queue(productQueue, true);
    }

    // Exchange
    @Bean
    public TopicExchange ecommerceExchange() {
        return new TopicExchange(exchange);
    }

    // Bindings
    @Bean
    public Binding orderBinding(Queue orderNotificationQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(orderNotificationQueue)
                .to(ecommerceExchange)
                .with("order.*"); // Routes: order.created, order.updated, etc.
    }

    @Bean
    public Binding paymentBinding(Queue paymentNotificationQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(paymentNotificationQueue)
                .to(ecommerceExchange)
                .with("payment.*"); // Routes: payment.completed, payment.refunded, etc.
    }

    @Bean
    public Binding productBinding(Queue productNotificationQueue, TopicExchange ecommerceExchange) {
        return BindingBuilder.bind(productNotificationQueue)
                .to(ecommerceExchange)
                .with("product.*"); // Routes: product.created, product.updated, etc.
    }

    // Message Converter (JSON)
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate with JSON converter
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
