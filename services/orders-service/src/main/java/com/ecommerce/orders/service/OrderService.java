package com.ecommerce.orders.service;

import com.ecommerce.orders.dto.OrderRequest;
import com.ecommerce.orders.dto.ProductDTO;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;
    
    @Value("${products.service.url}")
    private String productsServiceUrl;

    public Order createOrder(OrderRequest request) {
        // Call Products Service to get product details
        log.info("Calling Products Service for product: {}", request.getProductId());
        
        ProductDTO product = webClientBuilder.build()
            .get()
            .uri(productsServiceUrl + "/products/" + request.getProductId())
            .retrieve()
            .bodyToMono(ProductDTO.class)
            .block();

        if (product == null) {
            throw new RuntimeException("Product not found: " + request.getProductId());
        }

        if (product.getAvailableStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getAvailableStock());
        }

        // Calculate total
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        // Create order
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setCustomerId(request.getCustomerId());
        order.setProductId(request.getProductId());
        order.setProductName(product.getName());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        log.info("Order created: {} for product: {}", order.getOrderId(), product.getName());
        
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(String id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public Order updateOrderStatus(String id, String status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
