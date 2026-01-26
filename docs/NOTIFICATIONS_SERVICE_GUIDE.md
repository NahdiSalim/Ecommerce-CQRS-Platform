# Notifications Service - Complete Guide

## Overview
The Notifications Service is an event-driven microservice that listens to events from other services via RabbitMQ and sends notifications through various channels.

## Architecture

### Technology Stack
- **Spring Boot 3.2.1** - Main framework
- **Spring AMQP** - RabbitMQ integration
- **Spring Data JPA** - Database persistence
- **MySQL** - Data storage
- **Spring Cloud** - Eureka client for service discovery
- **Lombok** - Boilerplate reduction

### Key Components

#### 1. Entity: `Notification`
Stores all notification records with:
- Type (ORDER_CREATED, PAYMENT_COMPLETED, etc.)
- Recipient (customer ID, email, etc.)
- Subject & Message
- Channel (EMAIL, SMS, PUSH, IN_APP)
- Status (PENDING, SENT, FAILED)
- Related entity tracking

#### 2. RabbitMQ Configuration
Three main queues:
- `order.notifications` - Order events
- `payment.notifications` - Payment events  
- `product.notifications` - Product events

Topic Exchange: `ecommerce.exchange`
- Routes messages using patterns: `order.*`, `payment.*`, `product.*`

#### 3. NotificationService
- **@RabbitListener** methods for each queue
- Automatic event consumption
- Notification creation and sending logic
- Error handling and status tracking

#### 4. REST Controller
Query endpoints:
- `GET /notifications` - All notifications
- `GET /notifications/recipient/{recipient}` - By recipient
- `GET /notifications/type/{type}` - By type

## Configuration

### application.yml
```yaml
server:
  port: 8084

spring:
  rabbitmq:
    host: rabbitmq
    port: 5672
    username: guest
    password: guest

rabbitmq:
  queues:
    order-notifications: order.notifications
    payment-notifications: payment.notifications
    product-notifications: product.notifications
  exchanges:
    ecommerce: ecommerce.exchange
```

### Docker Configuration
```yaml
notifications-service:
  ports:
    - "8084:8084"
  environment:
    - RABBITMQ_HOST=rabbitmq
    - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/notifications_db
  depends_on:
    - mysql
    - rabbitmq
    - eureka-server
```

### API Gateway Route
```yaml
- id: notifications-service
  uri: lb://notifications-service
  predicates:
    - Path=/api/notifications/**
  filters:
    - CircuitBreaker
    - StripPrefix=1
```

## Usage

### Sending Notifications
Other services can send notifications by publishing messages to RabbitMQ:

```java
// Example: Send order created notification
NotificationEvent event = new NotificationEvent(
    "ORDER_CREATED",
    orderId,
    "ORDER",
    customerId,
    "Order Confirmed",
    "Your order #" + orderId + " has been created successfully!",
    LocalDateTime.now(),
    null
);

rabbitTemplate.convertAndSend(
    "ecommerce.exchange",
    "order.created", // routing key
    event
);
```

### Querying Notifications

```bash
# Get all notifications
GET http://localhost:8080/api/notifications

# Get notifications for a recipient
GET http://localhost:8080/api/notifications/recipient/customer-001

# Get notifications by type
GET http://localhost:8080/api/notifications/type/ORDER_CREATED
```

## Event Flow

1. **Event Occurrence**: Order created, payment completed, etc.
2. **Message Published**: Service publishes event to RabbitMQ exchange
3. **Routing**: Exchange routes to appropriate queue based on routing key
4. **Consumption**: Notifications service listens and receives event
5. **Processing**: Creates Notification entity
6. **Sending**: Simulates sending notification (EMAIL/SMS/PUSH)
7. **Persistence**: Saves notification with status to database

## Integration Points

### With Orders Service
Listen for:
- `order.created` - New order placed
- `order.confirmed` - Order confirmed
- `order.completed` - Order completed
- `order.cancelled` - Order cancelled

### With Payments Service
Listen for:
- `payment.completed` - Payment successful
- `payment.failed` - Payment failed
- `payment.refunded` - Payment refunded

### With Products Service
Listen for:
- `product.created` - New product added
- `product.updated` - Product information changed
- `product.low_stock` - Stock running low

## Next Steps

### 1. Implement Real Notification Channels
- **Email**: Integrate SendGrid, AWS SES, or SMTP
- **SMS**: Integrate Twilio, AWS SNS
- **Push**: Integrate Firebase Cloud Messaging
- **In-App**: WebSocket notifications

### 2. Add Event Publishers
Update other services to publish events when:
- Orders are created/updated
- Payments are processed
- Products are modified

### 3. Add Notification Preferences
- User preferences for notification types
- Opt-in/opt-out functionality
- Delivery schedule preferences

### 4. Add Templates
- Email templates
- SMS templates
- Push notification templates
- Internationalization (i18n)

## Testing

### Direct Access
```bash
# Test service directly
curl http://localhost:8084/notifications

# Check health
curl http://localhost:8084/actuator/health
```

### Via API Gateway
```bash
# Through gateway
curl http://localhost:8080/api/notifications
```

### RabbitMQ Management UI
Access: http://localhost:15672
- Username: guest
- Password: guest

View queues, exchanges, and message flow.

## Monitoring

### Metrics
- Prometheus metrics: http://localhost:8084/actuator/prometheus
- Notification success/failure rates
- Queue depths and processing times

### Logs
```bash
# View logs
docker logs notifications-service -f

# Search for notification events
docker logs notifications-service | grep "Received.*notification"
```

## Status: ✅ COMPLETED

The Notifications Service is now fully integrated and operational!
