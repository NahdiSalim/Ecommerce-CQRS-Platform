# CQRS & Event Sourcing Guide

## 🎯 Overview

The Products Service now supports **TWO approaches**:

1. **Simple REST API** - `/products` (existing, still works)
2. **CQRS with Axon** - `/cqrs/products` (new, using Event Sourcing)

---

## 🔄 CQRS Pattern Explained

### **Command Side (Write)**
- **Purpose**: Change state
- **Flow**: Command → Aggregate → Event → Event Store
- **Example**: Create Product, Update Stock

### **Query Side (Read)**
- **Purpose**: Read data
- **Flow**: Query → Projection → Database
- **Example**: Get Products, Get Product by ID

### **Benefits:**
- ✅ Separate read/write models
- ✅ Event sourcing (full audit trail)
- ✅ Scalability (independent scaling)
- ✅ Eventual consistency

---

## 📝 CQRS Endpoints

### **Create Product (Command)**
```
POST http://localhost:8081/cqrs/products
```

**Request:**
```json
{
  "name": "iPhone 15 Pro",
  "description": "Latest iPhone",
  "price": 999.99,
  "availableStock": 50
}
```

**What happens:**
1. Creates `CreateProductCommand`
2. Sends to `ProductAggregate`
3. Validates business rules
4. Publishes `ProductCreatedEvent`
5. Event stored in **Axon Server**
6. `ProductProjection` handles event
7. Updates read model (MySQL)

---

### **Get All Products (Query)**
```
GET http://localhost:8081/cqrs/products
```

**What happens:**
1. Creates `GetAllProductsQuery`
2. Sends to `ProductProjection`
3. Queries read model (MySQL)
4. Returns results

---

### **Get Product by ID (Query)**
```
GET http://localhost:8081/cqrs/products/{id}
```

---

### **Update Stock (Command)**
```
PATCH http://localhost:8081/cqrs/products/{id}/stock?newStock=100
```

**What happens:**
1. Creates `UpdateStockCommand`
2. Aggregate validates and publishes `StockReservedEvent`
3. Event stored in Axon Server
4. Projection updates read model

---

## 🔍 Comparison

| Feature | Simple REST (`/products`) | CQRS (`/cqrs/products`) |
|---------|--------------------------|-------------------------|
| **Complexity** | Low | Medium |
| **Event Sourcing** | ❌ No | ✅ Yes |
| **Audit Trail** | ❌ No | ✅ Full history |
| **Scalability** | Good | Excellent |
| **Use Case** | Simple CRUD | Complex domains |

---

## 📊 Event Sourcing Benefits

### **Traditional Approach:**
```
Products Table: [ID, Name, Price, Stock]
Update → Overwrites old data → Lost history
```

### **Event Sourcing:**
```
Event Store:
- ProductCreatedEvent (price: 999.99, stock: 50)
- StockReservedEvent (newStock: 45)
- StockReservedEvent (newStock: 40)

You can:
✅ Replay events
✅ Time travel
✅ Audit trail
✅ Debug issues
```

---

## 🎯 When to Use Which?

### **Use Simple REST** when:
- Simple CRUD operations
- No need for audit trail
- Getting started
- Prototyping

### **Use CQRS** when:
- Complex business logic
- Need full audit trail
- High scalability requirements
- Distributed systems

---

## 🔧 Axon Server

**Dashboard:** http://localhost:8024

You can see:
- Events stored
- Aggregates
- Query handlers
- Command handlers

---

## 🚀 Testing CQRS

### **1. Create Product via CQRS**
```bash
POST http://localhost:8081/cqrs/products
{
  "name": "Test Product",
  "description": "Testing CQRS",
  "price": 99.99,
  "availableStock": 10
}
```

### **2. Check Axon Server Dashboard**
Go to http://localhost:8024 → See the `ProductCreatedEvent`

### **3. Query Products**
```bash
GET http://localhost:8081/cqrs/products
```

### **4. Update Stock**
```bash
PATCH http://localhost:8081/cqrs/products/{id}/stock?newStock=5
```

### **5. Check Event Store**
Go to Axon Dashboard → See all events for that product

---

## 💡 Key Concepts

### **Aggregate**
- Business logic holder
- Validates commands
- Publishes events
- Reconstructed from events

### **Event**
- Immutable fact
- Past tense (ProductCreatedEvent)
- Stored forever
- Can be replayed

### **Projection**
- Builds read model
- Handles events
- Updates database
- Query handler

### **Command**
- Intent to change state
- Can be rejected
- Validated by aggregate

### **Query**
- Request for data
- Read-only
- No side effects

---

## 🎓 Next Steps

1. ✅ Test CQRS endpoints
2. ⏭️ Add CQRS to Orders Service
3. ⏭️ Add CQRS to Payments Service
4. ⏭️ Implement Sagas (distributed transactions)
5. ⏭️ Add compensation logic

---

**Both approaches work! Choose based on your needs.** 🚀
