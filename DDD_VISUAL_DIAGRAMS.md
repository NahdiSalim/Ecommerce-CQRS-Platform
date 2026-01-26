# 🎨 DDD Visual Diagrams
## E-Commerce Platform - Visual Guide for Teacher Presentation

---

## 📊 1. Bounded Contexts Overview

```
┌──────────────────────────────────────────────────────────────────────┐
│                    E-COMMERCE DOMAIN                                 │
│                                                                      │
│  ┌────────────────────┐         ┌────────────────────┐             │
│  │  BC1: PRODUCTS     │         │  BC2: ORDERS       │             │
│  │  📦                │         │  📋                │             │
│  │                    │         │                    │             │
│  │  Responsibility:   │         │  Responsibility:   │             │
│  │  • Catalog mgmt    │         │  • Order lifecycle │             │
│  │  • Stock control   │         │  • Customer orders │             │
│  │  • Pricing         │         │  • Order items     │             │
│  │                    │         │                    │             │
│  │  Aggregate:        │         │  Aggregate:        │             │
│  │  ProductAggregate  │         │  OrderAggregate    │             │
│  └──────────┬─────────┘         └──────────┬─────────┘             │
│             │                              │                        │
│             │         Events               │                        │
│             └──────────┬───────────────────┘                        │
│                        │                                            │
│  ┌────────────────────▼┐         ┌────────────────────┐            │
│  │  BC3: PAYMENTS     ││         │  BC4: NOTIFICATIONS│            │
│  │  💳                ││         │  🔔                │            │
│  │                    ││         │                    │            │
│  │  Responsibility:   ││         │  Responsibility:   │            │
│  │  • Payment process ││         │  • Event listening │            │
│  │  • Transaction mgmt││         │  • User alerts     │            │
│  │  • Validation      ││         │  • Multi-channel   │            │
│  │                    ││         │                    │            │
│  │  Aggregate:        ││         │  Entity:           │            │
│  │  PaymentAggregate  ││         │  Notification      │            │
│  └────────────────────┘│         └────────────────────┘            │
│                        │                                            │
└────────────────────────┼────────────────────────────────────────────┘
                         │
                         └─► All events flow through RabbitMQ
```

---

## 🔄 2. Event Flow Architecture

```
┌─────────────┐
│   USER      │
│   Action    │
└──────┬──────┘
       │
       ▼
┌────────────────────────────────────────────────────────────────┐
│                    API GATEWAY (Port 8080)                      │
│              Single entry point for all requests                │
└──────┬─────────────────────┬─────────────────────┬─────────────┘
       │                     │                     │
       ▼                     ▼                     ▼
┌──────────────┐      ┌──────────────┐     ┌──────────────┐
│  PRODUCTS    │      │   ORDERS     │     │  PAYMENTS    │
│  SERVICE     │      │   SERVICE    │     │  SERVICE     │
│  Port 8081   │      │  Port 8082   │     │  Port 8083   │
└──────┬───────┘      └──────┬───────┘     └──────┬───────┘
       │                     │                     │
       │ Command             │ Command             │ Command
       ▼                     ▼                     ▼
┌──────────────┐      ┌──────────────┐     ┌──────────────┐
│  AGGREGATE   │      │  AGGREGATE   │     │  AGGREGATE   │
│  Product     │      │  Order       │     │  Payment     │
│              │      │              │     │              │
│ Validates    │      │ Validates    │     │ Validates    │
│ Business     │      │ Business     │     │ Business     │
│ Rules        │      │ Rules        │     │ Rules        │
└──────┬───────┘      └──────┬───────┘     └──────┬───────┘
       │                     │                     │
       │ Emits Event         │ Emits Event         │ Emits Event
       ▼                     ▼                     ▼
┌─────────────────────────────────────────────────────────────┐
│                     EVENT STORE (MySQL)                      │
│              domain_event_entry table                        │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ global_index | payload_type | aggregate_id | payload│   │
│  ├─────────────────────────────────────────────────────┤   │
│  │     252      | ProductCreated...| abc-123  | {...}  │   │
│  │     253      | OrderCreatedEv...| def-456  | {...}  │   │
│  │     254      | PaymentValidat...| ghi-789  | {...}  │   │
│  └─────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────────────────────┘
                           │
       ┌───────────────────┼───────────────────┐
       │                   │                   │
       ▼                   ▼                   ▼
┌──────────────┐    ┌──────────────┐   ┌──────────────┐
│ PROJECTION   │    │ PROJECTION   │   │ PROJECTION   │
│ Product      │    │ Order        │   │ Payment      │
│              │    │              │   │              │
│ Updates      │    │ Updates      │   │ Updates      │
│ Read Model   │    │ Read Model   │   │ Read Model   │
└──────┬───────┘    └──────┬───────┘   └──────┬───────┘
       │                   │                   │
       │ Publishes         │ Publishes         │ Publishes
       ▼                   ▼                   ▼
┌─────────────────────────────────────────────────────────────┐
│                      RABBITMQ                                │
│                 ecommerce.exchange                           │
│                                                              │
│  Routing Keys:                                              │
│  • product.created     • order.created                      │
│  • product.deleted     • order.status.changed               │
│  • product.updated     • payment.completed                  │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│              NOTIFICATIONS SERVICE (Port 8084)               │
│                                                              │
│  Queues:                                                    │
│  • product.notifications                                    │
│  • order.notifications                                      │
│  • payment.notifications                                    │
│                                                              │
│  Creates notification for each event                        │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│              NOTIFICATIONS DATABASE                          │
│              notifications table                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 🏗️ 3. Aggregate Structure

### ProductAggregate

```
┌───────────────────────────────────────────────────────────┐
│              ProductAggregate (Aggregate Root)             │
├───────────────────────────────────────────────────────────┤
│                                                            │
│  State:                                                    │
│  • productId: String (Aggregate Identifier)               │
│  • name: String                                           │
│  • description: String                                    │
│  • price: BigDecimal                                      │
│  • availableStock: Integer                                │
│                                                            │
├───────────────────────────────────────────────────────────┤
│  Commands (What you can do):                              │
│  • CreateProductCommand                                   │
│  • UpdateStockCommand                                     │
│  • DeleteProductCommand                                   │
│                                                            │
├───────────────────────────────────────────────────────────┤
│  Events (What happened):                                  │
│  • ProductCreatedEvent                                    │
│  • StockReservedEvent                                     │
│  • ProductDeletedEvent                                    │
│                                                            │
├───────────────────────────────────────────────────────────┤
│  Business Rules:                                          │
│  ✅ Price must be > 0                                     │
│  ✅ Stock cannot be negative                              │
│  ✅ Product name cannot be empty                          │
│                                                            │
└───────────────────────────────────────────────────────────┘
```

### OrderAggregate

```
┌───────────────────────────────────────────────────────────┐
│              OrderAggregate (Aggregate Root)               │
├───────────────────────────────────────────────────────────┤
│                                                            │
│  State:                                                    │
│  • orderId: String (Aggregate Identifier)                 │
│  • customerId: String                                     │
│  • orderItems: List<OrderItem>                            │
│  • totalAmount: BigDecimal                                │
│  • status: OrderStatus (PENDING/CONFIRMED/COMPLETED)      │
│                                                            │
├───────────────────────────────────────────────────────────┤
│  Commands:                                                │
│  • CreateOrderCommand                                     │
│  • UpdateOrderStatusCommand                               │
│                                                            │
├───────────────────────────────────────────────────────────┤
│  Events:                                                  │
│  • OrderCreatedEvent                                      │
│  • OrderStatusUpdatedEvent                                │
│                                                            │
├───────────────────────────────────────────────────────────┤
│  Business Rules:                                          │
│  ✅ Order must have at least 1 item                       │
│  ✅ Total amount = sum of all items                       │
│  ✅ Status transitions must be valid:                     │
│     PENDING → CONFIRMED → COMPLETED                       │
│                                                            │
└───────────────────────────────────────────────────────────┘
```

---

## 📚 4. Ubiquitous Language Map

```
┌────────────────────────────────────────────────────────────────┐
│                  UBIQUITOUS LANGUAGE                            │
│          Shared vocabulary across team members                  │
└────────────────────────────────────────────────────────────────┘

┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│  PRODUCTS       │  │  ORDERS         │  │  PAYMENTS       │
│  CONTEXT        │  │  CONTEXT        │  │  CONTEXT        │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ • Product       │  │ • Order         │  │ • Payment       │
│ • Stock         │  │ • Customer      │  │ • Transaction   │
│ • SKU           │  │ • Order Item    │  │ • Authorization │
│ • Inventory     │  │ • Cart          │  │ • Refund        │
│ • Price         │  │ • Order Status  │  │ • Method        │
│ • Reservation   │  │ • Fulfillment   │  │ • Gateway       │
└─────────────────┘  └─────────────────┘  └─────────────────┘

Common Terms (All Contexts):
├─ Aggregate: Cluster of domain objects
├─ Event: Something that happened
├─ Command: Request to perform action
├─ Entity: Object with unique identity
└─ Repository: Access to stored entities
```

---

## 🎯 5. CQRS Pattern Visualization

```
                        USER REQUEST
                             │
                             │
            ┌────────────────┴────────────────┐
            │                                 │
            ▼                                 ▼
    ┌───────────────┐               ┌──────────────┐
    │   COMMAND     │               │    QUERY     │
    │   (Write)     │               │    (Read)    │
    └───────┬───────┘               └──────┬───────┘
            │                              │
            │                              │
            ▼                              ▼
    ┌────────────────┐            ┌───────────────┐
    │  Command Model │            │  Query Model  │
    │                │            │               │
    │ • Aggregates   │            │ • DTOs        │
    │ • Business     │            │ • Read        │
    │   Rules        │            │   Optimized   │
    │ • Validation   │            │ • Projections │
    └────────┬───────┘            └───────▲───────┘
             │                            │
             │ Emits Event                │
             ▼                            │
    ┌───────────────────────────────────┐ │
    │        EVENT STORE                 │ │
    │  (Single Source of Truth)          │ │
    └───────────────────────────────────┘ │
                                          │
                                   Updates│
                                          │
    ┌─────────────────────────────────────┘
    │
    │  Example Flow:
    │
    │  Command Side:
    │  POST /products → CreateProductCommand
    │  → ProductAggregate validates
    │  → ProductCreatedEvent stored
    │
    │  Query Side:
    │  GET /products → GetAllProductsQuery
    │  → ProductProjection reads from products table
    │  → Returns list of products
```

---

## 🔗 6. Context Integration Map

```
┌──────────────────────────────────────────────────────────────┐
│              ANTI-CORRUPTION LAYER PATTERN                    │
│     (Each context protects its own domain model)              │
└──────────────────────────────────────────────────────────────┘

    PRODUCTS Context              ORDERS Context
    ┌─────────────┐              ┌─────────────┐
    │             │              │             │
    │  Product    │              │   Order     │
    │  Model      │              │   Model     │
    │             │              │             │
    │  productId  │              │  orderId    │
    │  name       │  ───────────▶│  items      │
    │  price      │  Event       │  customerId │
    │  stock      │              │  status     │
    │             │              │             │
    └─────────────┘              └─────────────┘
          │                            │
          │                            │
          │   ┌──────────────────┐    │
          └──▶│   EVENT BUS      │◀───┘
              │   (RabbitMQ)     │
              └─────────┬────────┘
                        │
                        ▼
              ┌──────────────────┐
              │  NOTIFICATIONS   │
              │    Context       │
              │                  │
              │  Subscribes to   │
              │  all events      │
              │  without         │
              │  coupling        │
              └──────────────────┘

Key: Each context maintains its own model
     They communicate via domain events
     No direct dependencies between contexts
```

---

## 📊 7. Event Sourcing Flow

```
TRADITIONAL APPROACH:
┌─────────────────┐
│  products       │
│  Table          │
├─────────────────┤
│ id  │ name │qty│
│ 123 │Laptop│ 8 │  ← Only current state
└─────────────────┘
❌ Lost history: How did we get to 8?

EVENT SOURCING APPROACH:
┌──────────────────────────────────────────────────┐
│         domain_event_entry (Event Store)         │
├──────────────────────────────────────────────────┤
│ Event 1: ProductCreated(id=123, name="Laptop",   │
│          stock=10)                                │
│                                                   │
│ Event 2: StockReserved(id=123, reserved=2,       │
│          newStock=8)                              │
│                                                   │
│ Event 3: StockReserved(id=123, reserved=3,       │
│          newStock=5)                              │
└──────────────────────────────────────────────────┘
✅ Complete history preserved!
✅ Can replay to rebuild state
✅ Audit trail built-in
✅ Time travel possible

REBUILD CURRENT STATE:
Event 1: stock = 10
Event 2: stock = 10 - 2 = 8
Event 3: stock = 8 - 3 = 5
Current Stock = 5 ✓
```

---

## 🎓 8. Teacher Presentation Flow

### Slide 1: Introduction
```
"Our e-commerce platform implements Domain-Driven Design
with 4 Bounded Contexts, following DDD principles"
```

### Slide 2: Show Bounded Contexts
```
Point to diagram with 4 contexts:
- Products (Catalog management)
- Orders (Order lifecycle)
- Payments (Payment processing)
- Notifications (Event-driven alerts)
```

### Slide 3: Demonstrate Ubiquitous Language
```
Show code examples using business terms:
- ProductAggregate, not ProductTable
- OrderCreatedEvent, not OrderInsert
- StockReservation, not InventoryDeduction
```

### Slide 4: Show Aggregates
```
Open ProductAggregate.java
Highlight:
- Business rules enforcement
- Command handlers
- Event sourcing handlers
```

### Slide 5: Live Demo - Event Replay
```
Open dashboard: http://localhost:3030
1. Go to Event Replay tab
2. Show event store with all events
3. Create a product → Show event appears
4. Explain: "This is Event Sourcing - every
   state change captured as immutable event"
```

### Slide 6: Context Map
```
Show how contexts communicate:
- Via domain events (loose coupling)
- Through RabbitMQ (async messaging)
- No direct service-to-service calls
```

---

## 📝 Quick Reference Card for Teacher

```
┌────────────────────────────────────────────────────────┐
│            DDD IMPLEMENTATION CHECKLIST                 │
├────────────────────────────────────────────────────────┤
│                                                         │
│ ✅ Bounded Contexts: 4 microservices                  │
│    Products, Orders, Payments, Notifications           │
│                                                         │
│ ✅ Ubiquitous Language: Consistent business terms     │
│    Product, Order, Stock, Payment, etc.                │
│                                                         │
│ ✅ Aggregates: 3 main aggregates                      │
│    ProductAggregate, OrderAggregate, PaymentAggregate  │
│                                                         │
│ ✅ Domain Events: All state changes captured          │
│    ProductCreatedEvent, OrderCreatedEvent, etc.        │
│                                                         │
│ ✅ Event Sourcing: MySQL event store                  │
│    domain_event_entry table stores all events          │
│                                                         │
│ ✅ CQRS: Separate command and query models            │
│    Commands modify, Queries read                       │
│                                                         │
│ ✅ Event-Driven: RabbitMQ for async communication     │
│    Loose coupling between contexts                     │
│                                                         │
│ ✅ Strategic Design: Context map showing relationships │
│                                                         │
│ ✅ Tactical Design: Entities, aggregates, events      │
│                                                         │
└────────────────────────────────────────────────────────┘
```

---

**Use these diagrams during your presentation to visually explain DDD concepts!** 📊
