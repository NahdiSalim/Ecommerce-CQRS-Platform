# 🏗️ Domain-Driven Design (DDD) Documentation
## E-Commerce Event-Driven Platform

---

## 📚 What is Domain-Driven Design (DDD)?

**Domain-Driven Design** is a software development approach that focuses on:

1. **Understanding the business domain** deeply
2. **Creating a model** that reflects the business reality
3. **Using a common language** (Ubiquitous Language) between developers and business experts
4. **Organizing code** around business concepts, not technical layers

### Core DDD Concepts

| Concept | Description | Example in Our System |
|---------|-------------|----------------------|
| **Bounded Context** | A boundary within which a particular domain model applies | Products, Orders, Payments, Notifications |
| **Aggregate** | A cluster of domain objects treated as a single unit | ProductAggregate, OrderAggregate |
| **Entity** | An object with a unique identity that persists over time | Product, Order, Payment |
| **Value Object** | An immutable object without identity | Price, Address, Money |
| **Domain Event** | Something that happened in the domain | ProductCreatedEvent, OrderCreatedEvent |
| **Ubiquitous Language** | A common vocabulary shared by all team members | Product, Order, Stock, Payment |

---

## 🎯 Our DDD Implementation

### Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    E-COMMERCE DOMAIN                             │
│                                                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │
│  │   PRODUCTS   │  │    ORDERS    │  │   PAYMENTS   │         │
│  │   CONTEXT    │  │   CONTEXT    │  │   CONTEXT    │         │
│  │              │  │              │  │              │         │
│  │ - Product    │  │ - Order      │  │ - Payment    │         │
│  │ - Stock      │  │ - OrderItem  │  │ - Amount     │         │
│  │ - Price      │  │ - Customer   │  │ - Status     │         │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘         │
│         │                  │                  │                  │
│         └──────────────────┴──────────────────┘                 │
│                            │                                     │
│                            ▼                                     │
│                  ┌──────────────────┐                           │
│                  │  NOTIFICATIONS   │                           │
│                  │    CONTEXT       │                           │
│                  │                  │                           │
│                  │ - Notification   │                           │
│                  │ - Recipient      │                           │
│                  │ - Channel        │                           │
│                  └──────────────────┘                           │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🎨 Bounded Contexts

### BC1: Products Context 📦

**Purpose**: Manage product catalog, inventory, and stock

**Ubiquitous Language:**
- **Product**: An item available for sale
- **Stock**: The quantity of a product available
- **SKU** (Stock Keeping Unit): Unique identifier for a product
- **Price**: The cost of a product
- **Inventory**: The collection of all products and their stock levels
- **Stock Reservation**: Temporarily holding stock for an order

**Aggregates:**
```
ProductAggregate
├── productId (Identity)
├── name
├── description
├── price (Value Object)
└── availableStock
```

**Domain Events:**
- `ProductCreatedEvent`: A new product was added to the catalog
- `StockReservedEvent`: Stock was reserved for an order
- `ProductDeletedEvent`: A product was removed from the catalog

**Business Rules:**
- ✅ Product price must be greater than zero
- ✅ Stock cannot be negative
- ✅ Stock reservation must not exceed available stock

**Implementation:**
```
services/products-service/
├── aggregate/
│   └── ProductAggregate.java       # Domain logic
├── command/
│   ├── CreateProductCommand.java
│   ├── UpdateStockCommand.java
│   └── DeleteProductCommand.java
├── entity/
│   └── Product.java                # Read model
└── projection/
    └── ProductProjection.java      # Event handlers
```

---

### BC2: Orders Context 📋

**Purpose**: Handle customer orders and order lifecycle

**Ubiquitous Language:**
- **Order**: A customer's request to purchase products
- **Order Item**: A specific product and quantity in an order
- **Customer**: The person placing the order
- **Order Status**: Current state of the order (PENDING, CONFIRMED, COMPLETED, CANCELLED)
- **Order Total**: The sum of all items in the order
- **Order Fulfillment**: The process of completing an order

**Aggregates:**
```
OrderAggregate
├── orderId (Identity)
├── customerId
├── orderItems (Collection)
│   ├── productId
│   ├── productName
│   ├── quantity
│   └── price
├── totalAmount (Value Object)
└── status (Value Object)
```

**Domain Events:**
- `OrderCreatedEvent`: A new order was placed
- `OrderStatusUpdatedEvent`: Order moved to a new status
- `OrderCancelledEvent`: Order was cancelled

**Business Rules:**
- ✅ Order must have at least one item
- ✅ Order total must match sum of item prices
- ✅ Status transitions must follow allowed paths:
  - PENDING → CONFIRMED → COMPLETED
  - PENDING → CANCELLED
- ✅ Cannot modify completed or cancelled orders

**Implementation:**
```
services/orders-service/
├── aggregate/
│   └── OrderAggregate.java
├── command/
│   ├── CreateOrderCommand.java
│   └── UpdateOrderStatusCommand.java
├── entity/
│   └── Order.java
└── projection/
    └── OrderProjection.java
```

---

### BC3: Payments Context 💳

**Purpose**: Process and validate payments

**Ubiquitous Language:**
- **Payment**: A financial transaction for an order
- **Payment Method**: How the payment is made (CREDIT_CARD, PAYPAL, BANK_TRANSFER)
- **Payment Status**: State of the payment (PENDING, VALIDATED, FAILED)
- **Transaction**: A single payment operation
- **Payment Gateway**: External service for processing payments
- **Authorization**: Approval to charge a payment method

**Aggregates:**
```
PaymentAggregate
├── paymentId (Identity)
├── orderId
├── amount (Value Object)
├── currency
├── paymentMethod (Value Object)
└── status (Value Object)
```

**Domain Events:**
- `PaymentValidatedEvent`: Payment was successfully processed
- `PaymentFailedEvent`: Payment processing failed

**Business Rules:**
- ✅ Payment amount must match order total
- ✅ Payment method must be valid
- ✅ Cannot process payment twice for same order
- ✅ Failed payment can be retried

**Implementation:**
```
services/payments-service/
├── aggregate/
│   └── PaymentAggregate.java
├── command/
│   └── ProcessPaymentCommand.java
├── entity/
│   └── Payment.java
└── projection/
    └── PaymentProjection.java
```

---

### BC4: Notifications Context 🔔

**Purpose**: Send notifications to users about system events

**Ubiquitous Language:**
- **Notification**: A message sent to inform users of an event
- **Recipient**: The person receiving the notification
- **Channel**: The medium for sending (EMAIL, SMS, IN_APP, PUSH)
- **Template**: Pre-defined message format
- **Delivery Status**: Whether notification was sent successfully
- **Event Type**: The kind of event that triggered the notification

**Entities:**
```
Notification
├── notificationId (Identity)
├── type (PRODUCT_CREATED, ORDER_CREATED, etc.)
├── recipient
├── subject
├── message
├── channel
├── status (PENDING, SENT, FAILED)
├── relatedEntityId
├── relatedEntityType
├── createdAt
└── sentAt
```

**Domain Events:**
- Events are **consumed** from other contexts via RabbitMQ
- No domain events are **produced** (notifications are a side effect)

**Business Rules:**
- ✅ Each event must trigger appropriate notification
- ✅ Failed notifications should be retryable
- ✅ Notifications are asynchronous (don't block business operations)

**Implementation:**
```
services/notifications-service/
├── entity/
│   └── Notification.java
├── service/
│   └── NotificationService.java      # RabbitMQ listeners
└── controller/
    └── NotificationController.java   # Query notifications
```

---

## 🔗 Context Relationships

### Context Map

```
                    ┌─────────────────┐
                    │    PRODUCTS     │
                    │     CONTEXT     │
                    └────────┬────────┘
                             │
                             │ publishes ProductCreatedEvent
                             │ publishes StockReservedEvent
                             │
                             ▼
┌────────────────┐   ┌──────────────────┐   ┌─────────────────┐
│     ORDERS     │──▶│    RABBITMQ      │◀──│    PAYMENTS     │
│    CONTEXT     │   │  (Event Bus)     │   │    CONTEXT      │
└────────┬───────┘   └────────┬─────────┘   └────────┬────────┘
         │                    │                       │
         │ publishes          │ publishes            │ publishes
         │ OrderCreatedEvent  │ events               │ PaymentValidatedEvent
         │                    │                       │
         └────────────────────┼───────────────────────┘
                              │
                              ▼
                    ┌──────────────────┐
                    │  NOTIFICATIONS   │
                    │     CONTEXT      │
                    │                  │
                    │  (Consumes all   │
                    │   domain events) │
                    └──────────────────┘
```

### Integration Patterns

1. **Products → Orders**: Orders service calls Products service to check stock availability
2. **Orders → Payments**: Orders trigger payment processing
3. **All → Notifications**: All contexts publish events to RabbitMQ, consumed by Notifications

---

## 📖 Complete Ubiquitous Language Dictionary

### Cross-Context Terms

| Term | Definition | Contexts |
|------|------------|----------|
| **Aggregate** | A cluster of domain objects with a root entity | All |
| **Event** | Something that happened in the past | All |
| **Command** | A request to perform an action | Products, Orders, Payments |
| **Entity** | Object with unique identity | All |
| **Repository** | Interface to access entities | All |

### Products Context

| Term | Definition |
|------|------------|
| **Product** | An item in the catalog with name, description, price, and stock |
| **Stock** | The quantity of a product available for sale |
| **SKU** | Stock Keeping Unit - unique product identifier |
| **Inventory** | The complete collection of products and their quantities |
| **Stock Reservation** | Temporarily allocating stock for a pending order |
| **Price** | The monetary value of a product in the system currency |

### Orders Context

| Term | Definition |
|------|------------|
| **Order** | A customer request to purchase one or more products |
| **Order Item** | A line in an order containing product ID, name, quantity, and price |
| **Customer** | The person placing the order |
| **Order Status** | The current state: PENDING, CONFIRMED, COMPLETED, CANCELLED |
| **Order Total** | The sum of all order items |
| **Cart** | Temporary collection of products before order creation |

### Payments Context

| Term | Definition |
|------|------------|
| **Payment** | A financial transaction associated with an order |
| **Payment Method** | The way payment is made: CREDIT_CARD, PAYPAL, BANK_TRANSFER |
| **Payment Status** | Current state: PENDING, VALIDATED, FAILED |
| **Transaction** | A single payment attempt |
| **Authorization** | Approval from payment gateway to charge customer |
| **Refund** | Returning money to customer for cancelled order |

### Notifications Context

| Term | Definition |
|------|------------|
| **Notification** | A message informing users about system events |
| **Recipient** | The user receiving the notification |
| **Channel** | Delivery method: EMAIL, SMS, IN_APP, PUSH |
| **Template** | Pre-defined message structure |
| **Delivery Status** | Whether notification was successfully sent |
| **Event Type** | Category of event that triggered notification |

---

## 🎯 Aggregates Deep Dive

### Why Aggregates Matter

Aggregates enforce **consistency boundaries** and **business rules**.

### Aggregate Design Rules

1. **One Aggregate Root per aggregate** - The root entity controls access
2. **External references by ID only** - Aggregates reference others by ID, not direct object references
3. **Transactions stay within aggregate boundary** - One transaction = one aggregate
4. **Small aggregates** - Keep them focused on a single business concept

### Our Aggregates

#### ProductAggregate (Root: Product)

```java
@Aggregate
public class ProductAggregate {
    @AggregateIdentifier
    private String productId;
    
    private String name;
    private BigDecimal price;
    private Integer availableStock;
    
    @CommandHandler
    public ProductAggregate(CreateProductCommand cmd) {
        // Business rules validation
        if (cmd.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        
        // Emit event
        apply(new ProductCreatedEvent(...));
    }
    
    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        // Update aggregate state
        this.productId = event.getProductId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.availableStock = event.getAvailableStock();
    }
}
```

**Invariants (Rules always true):**
- ✅ Product ID is immutable once created
- ✅ Price is always positive
- ✅ Stock is never negative

#### OrderAggregate (Root: Order)

```java
@Aggregate
public class OrderAggregate {
    @AggregateIdentifier
    private String orderId;
    
    private String customerId;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private OrderStatus status;
    
    @CommandHandler
    public void handle(UpdateOrderStatusCommand cmd) {
        // Business rules
        if (!isValidStatusTransition(this.status, cmd.getNewStatus())) {
            throw new IllegalStateException("Invalid status transition");
        }
        
        apply(new OrderStatusUpdatedEvent(...));
    }
}
```

**Invariants:**
- ✅ Order must have at least one item
- ✅ Status transitions follow business rules
- ✅ Total amount matches sum of items

---

## 📊 Domain Events Catalog

### Event Sourcing Pattern

All state changes are captured as **immutable events** in the event store.

### Events by Context

| Context | Event | When It Happens | Data Included |
|---------|-------|----------------|---------------|
| **Products** | `ProductCreatedEvent` | New product added to catalog | productId, name, description, price, stock |
| **Products** | `StockReservedEvent` | Stock allocated for order | productId, newStock, reservedQuantity |
| **Products** | `ProductDeletedEvent` | Product removed from catalog | productId, name, reason |
| **Orders** | `OrderCreatedEvent` | Customer places order | orderId, customerId, items, totalAmount |
| **Orders** | `OrderStatusUpdatedEvent` | Order status changes | orderId, oldStatus, newStatus |
| **Payments** | `PaymentValidatedEvent` | Payment successfully processed | paymentId, orderId, amount, method |
| **Payments** | `PaymentFailedEvent` | Payment processing failed | paymentId, orderId, reason |

### Event Flow Example

```
User creates product "Laptop" for $1000 with 10 units
           ↓
ProductAggregate emits ProductCreatedEvent
           ↓
Event stored in Event Store (domain_event_entry table)
           ↓
ProductProjection handles event → Updates read model (products table)
           ↓
Event published to RabbitMQ
           ↓
NotificationService receives event
           ↓
Notification created: "Product 'Laptop' has been created"
```

---

## 🏛️ Strategic DDD Patterns Used

### 1. **Bounded Context**
- ✅ 4 clear contexts: Products, Orders, Payments, Notifications
- ✅ Each context has its own database
- ✅ Each context is a separate microservice

### 2. **Ubiquitous Language**
- ✅ Consistent terminology within each context
- ✅ Code reflects business language
- ✅ Events named in past tense (e.g., `ProductCreated`)

### 3. **Aggregates**
- ✅ Clear aggregate roots (Product, Order, Payment)
- ✅ Consistency boundaries enforced
- ✅ Business rules validated in aggregates

### 4. **Domain Events**
- ✅ All state changes captured as events
- ✅ Events are immutable
- ✅ Events enable loose coupling between contexts

### 5. **Event Sourcing**
- ✅ Event store (domain_event_entry) as source of truth
- ✅ Current state derived from events
- ✅ Complete audit trail

### 6. **CQRS**
- ✅ Separate command and query models
- ✅ Commands change state (CreateProductCommand)
- ✅ Queries read state (GetAllProductsQuery)

---

## 📁 Project Structure (DDD Layers)

```
services/
├── products-service/
│   ├── aggregate/          # Domain Layer - Business logic
│   │   └── ProductAggregate.java
│   ├── command/            # Application Layer - Commands
│   │   ├── CreateProductCommand.java
│   │   └── UpdateStockCommand.java
│   ├── query/              # Application Layer - Queries
│   │   ├── GetAllProductsQuery.java
│   │   └── GetProductByIdQuery.java
│   ├── entity/             # Domain Layer - Entities
│   │   └── Product.java
│   ├── projection/         # Application Layer - Read model
│   │   └── ProductProjection.java
│   ├── repository/         # Infrastructure Layer - Persistence
│   │   └── ProductRepository.java
│   └── controller/         # Presentation Layer - API
│       ├── ProductCQRSController.java
│       └── EventReplayController.java
```

### DDD Layers in Our Architecture

```
┌─────────────────────────────────────────────────────────┐
│              PRESENTATION LAYER                          │
│         (REST Controllers, API Gateway)                  │
│  ProductCQRSController, OrderController, etc.           │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│              APPLICATION LAYER                           │
│         (Commands, Queries, Projections)                 │
│  CreateProductCommand, GetAllProductsQuery              │
│  ProductProjection, OrderProjection                      │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│                 DOMAIN LAYER                             │
│         (Aggregates, Entities, Events)                   │
│  ProductAggregate, OrderAggregate                        │
│  ProductCreatedEvent, OrderCreatedEvent                  │
│  BUSINESS RULES ENFORCED HERE                            │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│            INFRASTRUCTURE LAYER                          │
│    (Repositories, Event Store, RabbitMQ)                │
│  ProductRepository, MySQL, RabbitTemplate               │
└─────────────────────────────────────────────────────────┘
```

---

## 🎓 What to Show Your Teacher

### 1. **Bounded Contexts** ✅
- Show the 4 microservices (Products, Orders, Payments, Notifications)
- Explain each context's responsibility
- Show how they communicate via events

### 2. **Ubiquitous Language** ✅
- Present the language dictionary above
- Show how code uses business terms (Order, Product, Payment)
- Demonstrate consistency in naming

### 3. **Aggregates** ✅
- Show ProductAggregate, OrderAggregate, PaymentAggregate
- Explain business rules enforcement
- Demonstrate aggregate boundaries

### 4. **Domain Events** ✅
- Show Event Replay Dashboard with real events
- Explain how events capture state changes
- Demonstrate event sourcing

### 5. **Architecture Diagram** ✅
- Show the bounded context map
- Explain relationships between contexts
- Demonstrate event-driven communication

---

## 📝 Summary

### DDD Principles Applied

| Principle | Implementation |
|-----------|---------------|
| **Bounded Contexts** | 4 separate microservices with clear boundaries |
| **Ubiquitous Language** | Consistent business terminology throughout |
| **Aggregates** | ProductAggregate, OrderAggregate, PaymentAggregate |
| **Domain Events** | All state changes captured as events |
| **Event Sourcing** | Events stored in event store as source of truth |
| **CQRS** | Commands and Queries separated |
| **Strategic Design** | Context map showing relationships |
| **Tactical Design** | Aggregates, entities, value objects, events |

### Why This Matters

DDD ensures:
- ✅ **Business logic in the right place** (Domain layer)
- ✅ **Code reflects business reality** (Ubiquitous language)
- ✅ **Clear boundaries** (Bounded contexts)
- ✅ **Maintainability** (Organized by domain concepts)
- ✅ **Scalability** (Independent contexts/services)
- ✅ **Flexibility** (Can evolve each context independently)

---

**🎉 Your e-commerce platform is a complete DDD implementation with Event Sourcing and CQRS!**
