# Architecture Documentation

## System Architecture

### Microservices Communication Flow

```
Client Request
    ↓
API Gateway (8080)
    ↓
┌───────────────────────────────────┐
│   Service Discovery (Eureka)      │
└───────────────────────────────────┘
    ↓
┌─────────────┬─────────────┬─────────────┐
│  Products   │   Orders    │  Payments   │
│  Service    │   Service   │  Service    │
└──────┬──────┴──────┬──────┴──────┬──────┘
       │             │              │
       └─────────────┴──────────────┘
                     │
            ┌────────┴─────────┐
            │                  │
    ┌───────▼───────┐  ┌──────▼──────┐
    │ Axon Server   │  │   MySQL     │
    │ (Event Store) │  │ (Read Model)│
    └───────────────┘  └─────────────┘
```

## CQRS Flow

### Command Flow (Write)
1. Client sends command to REST API
2. CommandGateway dispatches to Aggregate
3. Aggregate validates business rules
4. Aggregate emits Event
5. Event stored in Axon Server (Event Store)
6. Event Handler updates Read Model (MySQL)

### Query Flow (Read)
1. Client sends query to REST API
2. QueryGateway dispatches to Projection
3. Projection queries MySQL (Read Model)
4. Results returned to client

## Event Sourcing

### Why Event Sourcing?

Traditional systems store current state:
```
Product { id: 1, name: "Laptop", stock: 45 }
```

Event Sourcing stores all changes:
```
ProductCreatedEvent { id: 1, name: "Laptop", stock: 50 }
StockReservedEvent { id: 1, quantity: 5 }
Current state = replay events → stock: 45
```

**Benefits:**
- Complete audit trail
- Time travel (replay to any point)
- Event replay for debugging
- New projections from existing events

## Saga Pattern (Order Fulfillment)

Distributed transaction across multiple services:

```
1. OrderCreatedEvent
   ↓
2. ReserveStockCommand → Products Service
   ↓
3. StockReservedEvent
   ↓
4. ValidatePaymentCommand → Payments Service
   ↓
5. PaymentValidatedEvent
   ↓
6. UpdateOrderStatusCommand → Orders Service
   ↓
7. Order Status = CONFIRMED

If payment fails:
5. PaymentFailedEvent
   ↓
6. ReleaseStockCommand → Products Service (compensating transaction)
   ↓
7. Order Status = CANCELLED
```

## Configuration Management

Config Server provides centralized configuration:

```
Config Server (8888)
    ↓
┌─────────────────────────────┐
│  products-service.yml       │
│  orders-service.yml         │
│  payments-service.yml       │
└─────────────────────────────┘
    ↓
Services fetch config on startup
```

## Service Discovery

Eureka enables dynamic service location:

1. Services register with Eureka on startup
2. Services periodically send heartbeats
3. API Gateway queries Eureka for service locations
4. Requests routed to healthy instances
5. Supports multiple instances (load balancing)

## API Gateway Responsibilities

- **Routing**: Route requests to appropriate service
- **Load Balancing**: Distribute load across service instances
- **Circuit Breaking**: Prevent cascading failures
- **CORS**: Enable cross-origin requests
- **Rate Limiting**: Protect services from overload (future)
- **Authentication**: Centralized auth (future)

## Data Consistency

### Eventual Consistency

Read model (MySQL) is eventually consistent with write model (Event Store):

1. Command executed → Event emitted
2. Event stored in Event Store
3. Event Handler updates Read Model (async)
4. Brief delay before query reflects change

**Trade-off:**
- Immediate consistency not guaranteed
- Higher scalability and performance
- Acceptable for most business scenarios

## Monitoring Strategy

### Metrics (Prometheus + Grafana)

- Request rate and latency
- Error rates
- JVM metrics (memory, threads, GC)
- Custom business metrics

### Tracing (Zipkin)

- Track requests across services
- Identify bottlenecks
- Visualize service dependencies

### Axon Dashboard

- Monitor event store
- View command/query execution
- Replay events for debugging

## Scalability

Each service can be scaled independently:

```bash
# Scale Products Service to 3 instances
java -jar products-service.jar --server.port=8081
java -jar products-service.jar --server.port=8091
java -jar products-service.jar --server.port=8092
```

API Gateway automatically load balances across all instances.

## Security Considerations (Future)

1. **Authentication**: JWT tokens via API Gateway
2. **Authorization**: Role-based access control
3. **Encryption**: TLS for inter-service communication
4. **Secrets Management**: Vault for credentials
5. **API Keys**: Rate limiting per client

## Technology Decisions

| Decision | Rationale |
|----------|-----------|
| Axon Framework | Mature CQRS/ES framework, excellent developer experience |
| MySQL | Familiar, reliable for read models |
| Spring Cloud | Industry standard for microservices |
| Docker Compose | Simple local development environment |
| Prometheus/Grafana | Industry standard observability stack |
