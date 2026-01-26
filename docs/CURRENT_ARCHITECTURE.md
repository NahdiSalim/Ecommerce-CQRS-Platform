# Current E-Commerce Microservices Architecture

## Overview
This is a complete microservices-based e-commerce platform using **CQRS (Command Query Responsibility Segregation)** pattern with **Event Sourcing** powered by Axon Framework.

## Architecture Components

### Infrastructure Services

#### 1. **Config Server** (Port 8888)
- Centralized configuration management
- Provides configuration to all microservices
- Native file-based configuration

#### 2. **Eureka Server** (Port 8761)
- Service discovery and registration
- All microservices register here
- Enables dynamic service-to-service communication

#### 3. **API Gateway** (Port 8080)
- Single entry point for all client requests
- Routes requests to appropriate microservices
- Circuit breaker integration (Resilience4j)
- Routes:
  - `/api/cqrs/products/**` → Products Service
  - `/api/cqrs/orders/**` → Orders Service
  - `/api/cqrs/payments/**` → Payments Service

#### 4. **MySQL Database** (Port 3306)
- Stores read models (projections)
- Stores event store (domain_event_entry, token_entry tables)
- Separate databases: products_db, orders_db, payments_db

#### 5. **RabbitMQ** (Port 5672, Management: 15672)
- Message broker (currently available but not actively used)
- Ready for async event-driven communication

#### 6. **Prometheus** (Port 9090)
- Metrics collection from all services
- Scrapes /actuator/prometheus endpoints

#### 7. **Grafana** (Port 3000)
- Metrics visualization dashboards
- Connected to Prometheus

#### 8. **Zipkin** (Port 9411)
- Distributed tracing

---

## Business Microservices

### 1. **Products Service** (Port 8081)

**Purpose**: Manage product catalog

**CQRS Implementation**:
- **Commands**: CreateProductCommand, UpdateStockCommand
- **Events**: ProductCreatedEvent, StockReservedEvent
- **Queries**: GetAllProductsQuery, GetProductByIdQuery
- **Aggregate**: ProductAggregate (event-sourced)
- **Projection**: ProductProjection (builds read model)

**Key Features**:
- Full CQRS with Axon Framework
- JPA-based event storage (MySQL)
- Circuit breaker for resilience
- REST and CQRS endpoints

**Endpoints**:
- `GET /cqrs/products` - Query all products
- `POST /cqrs/products` - Create product (command)
- `GET /cqrs/products/{id}` - Query product by ID
- `PATCH /cqrs/products/{id}/stock` - Update stock (command)

---

### 2. **Orders Service** (Port 8082)

**Purpose**: Handle customer orders

**CQRS Implementation**:
- **Commands**: CreateOrderCommand, UpdateOrderStatusCommand
- **Events**: OrderCreatedEvent, OrderStatusChangedEvent
- **Queries**: GetAllOrdersQuery, GetOrderByIdQuery
- **Aggregate**: OrderAggregate (event-sourced)
- **Projection**: OrderProjection (builds read model)

**Key Features**:
- Validates product availability with Products Service
- Order workflow: PENDING → CONFIRMED → COMPLETED
- JPA-based event storage

**Endpoints**:
- `GET /cqrs/orders` - Query all orders
- `POST /cqrs/orders` - Create order (command)
- `GET /cqrs/orders/{id}` - Query order by ID
- `PATCH /cqrs/orders/{id}/status` - Update status (command)

---

### 3. **Payments Service** (Port 8083)

**Purpose**: Process payments

**CQRS Implementation**:
- **Commands**: ProcessPaymentCommand, RefundPaymentCommand
- **Events**: PaymentProcessedEvent, PaymentRefundedEvent
- **Queries**: GetAllPaymentsQuery, GetPaymentByIdQuery
- **Aggregate**: PaymentAggregate (event-sourced)
- **Projection**: PaymentProjection (builds read model)

**Key Features**:
- Multiple payment methods (CREDIT_CARD, DEBIT_CARD, PAYPAL, BANK_TRANSFER)
- Payment status tracking
- JPA-based event storage

**Endpoints**:
- `GET /cqrs/payments` - Query all payments
- `POST /cqrs/payments` - Process payment (command)
- `GET /cqrs/payments/{id}` - Query payment by ID
- `POST /cqrs/payments/{id}/refund` - Refund payment (command)

---

## Frontend

### React Dashboard (Port 3030)

**Technology**: React + Webpack Dev Server

**Features**:
- Product management (create, view, delete)
- Order management (create, view, update status)
- Payment management (process, view)
- Real-time updates via CQRS queries
- Proxy to API Gateway for all backend calls

**Components**:
- `Products.js` - Product catalog management
- `Orders.js` - Order workflow management
- `Payments.js` - Payment processing

---

## Key Technologies & Patterns

### CQRS Pattern with Axon Framework
- **Command Side**: Handles state changes via Commands → Aggregates → Events
- **Query Side**: Handles reads via Queries → Projections (Read Models)
- **Event Store**: MySQL-based (domain_event_entry table)
- **Configuration**: `axon.axonserver.enabled=false` (using JPA storage)

### Event Sourcing
- All state changes captured as events
- Events stored in event store
- Aggregates rebuilt from event history
- Eventual consistency between command and query models

### Resilience Patterns
- Circuit Breaker (Resilience4j)
- Retry mechanisms
- Timeout handling
- Health checks for all services

### Service Communication
- **Synchronous**: REST via Eureka service discovery
- **Asynchronous**: Events (internal via Axon, external ready via RabbitMQ)

---

## Data Flow Example: Creating an Order

1. **Frontend** → `POST /api/cqrs/orders` to API Gateway
2. **API Gateway** → Routes to Orders Service
3. **Orders Service**:
   - Creates `CreateOrderCommand`
   - Command handled by `OrderAggregate`
   - Validates product with Products Service
   - Emits `OrderCreatedEvent`
   - Event stored in event store (MySQL)
   - `OrderProjection` handles event
   - Updates read model (orders table)
4. **Frontend** → `GET /api/cqrs/orders` (query)
5. **Orders Service** → Returns data from read model

---

## Issue Fixed: Axon Server Connection

**Problem**: Services tried to connect to Axon Server on startup, causing 500 errors when unavailable.

**Solution**: Disabled Axon Server in all service configurations:
```yaml
axon:
  axonserver:
    enabled: false  # Use JPA event storage instead
  eventhandling:
    processors:
      default:
        mode: tracking  # Tracking mode for JPA
```

**Result**: Services now use MySQL for event storage, no external Axon Server needed.

---

## Monitoring & Observability

1. **Health Checks**: `/actuator/health` on all services
2. **Metrics**: `/actuator/prometheus` scraped by Prometheus
3. **Dashboards**: Grafana visualizes metrics
4. **Tracing**: Zipkin for distributed traces
5. **Service Registry**: Eureka dashboard shows all services

---

## Next Steps

Adding **Notifications Service** with RabbitMQ integration to send notifications on:
- Order creation
- Payment completion
- Order status changes
