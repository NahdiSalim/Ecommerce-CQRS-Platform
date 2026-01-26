# 🔄 Event Sourcing & Event Replay - Explained Simply

## What is Event Sourcing?

Instead of storing **current state**, Event Sourcing stores **all changes** as events.

### Traditional Approach (CRUD):
```
Products Table:
ID    | Name   | Price | Stock
------|--------|-------|------
123   | Laptop | $1000 | 8
```
**Problem:** You don't know HOW it got to 8 stock!

### Event Sourcing Approach:
```
Event Store:
Event #1: ProductCreated (Laptop, $1000, stock=10)
Event #2: StockReserved (Laptop, quantity=2, newStock=8)
```
**Benefit:** You know EXACTLY what happened and when!

---

## 🎬 How Event Replay Works

### Current State Calculation

Current state = **Replay all events** in order:

```
Step 1: ProductCreatedEvent → Stock = 10
Step 2: StockReservedEvent (-2) → Stock = 8
Step 3: StockReservedEvent (-3) → Stock = 5

Current Stock = 5
```

### Time Travel

Want to know stock at 10:05 AM? Replay events **until 10:05 AM**!

```
Events until 10:05 AM:
Event #1 (10:00): ProductCreated → Stock = 10
Event #2 (10:03): StockReserved → Stock = 8

Stock at 10:05 AM = 8
```

---

## 🏗️ Architecture in Our System

### Event Flow Diagram

```
┌─────────────────────────────────────────────────────────┐
│                  USER ACTION                             │
│         (Create Product via Frontend)                    │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│               API GATEWAY                                │
│         POST /api/cqrs/products                          │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│          PRODUCTS SERVICE (Command Side)                 │
│                                                          │
│  CreateProductCommand → ProductAggregate                 │
│         ↓                                                │
│  ProductCreatedEvent emitted                             │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│              EVENT STORE (MySQL)                         │
│        domain_event_entry table                          │
│                                                          │
│  Stores event PERMANENTLY:                               │
│  - Event type                                            │
│  - Aggregate ID                                          │
│  - Payload (JSON)                                        │
│  - Timestamp                                             │
│  - Sequence number                                       │
└────────────────────┬────────────────────────────────────┘
                     │
        ┌────────────┴────────────┐
        │                         │
        ▼                         ▼
┌──────────────────┐    ┌──────────────────────┐
│ ProductProjection│    │ RabbitMQ Publisher   │
│  (Query Side)    │    │                      │
│                  │    │ Sends event to       │
│ Updates products │    │ ecommerce.exchange   │
│ read model table │    │                      │
└──────────────────┘    └─────────┬────────────┘
                                  │
                                  ▼
                        ┌──────────────────────┐
                        │ NOTIFICATIONS SERVICE│
                        │                      │
                        │ Receives event       │
                        │ Creates notification │
                        │ Saves to DB          │
                        └──────────────────────┘
```

---

## 📊 Event Store Structure

### Domain Event Entry Table

Every event stored has:

| Field | Description | Example |
|-------|-------------|---------|
| `global_index` | Unique event number | 157 |
| `type` | Domain type | "0" |
| `aggregate_identifier` | Which product/order | "abc-123-def" |
| `sequence_number` | Event # for this aggregate | 3 |
| `event_identifier` | Unique event ID | "xyz-789" |
| `time_stamp` | When it happened | "2026-01-20T10:30:00" |
| `payload_type` | Event class name | "ProductCreatedEvent" |
| `payload` | Event data (JSON) | `{"name":"Laptop"...}` |
| `meta_data` | Additional info | `{"userId":"admin"}` |

---

## 🎯 Why Event Replay Matters for Your Project

### 1. Meets Teacher's Requirements ✅
The teacher specifically asked for **"Dashboard Event Replay"** - this is it!

### 2. Demonstrates Event Sourcing ✅
Shows you understand the **core concept** of Event Sourcing:
- Events are the source of truth
- Current state is derived from events
- Events are immutable

### 3. Debugging Power 🔍
When something goes wrong:
1. Check Event Replay dashboard
2. See exactly which events fired
3. View event payloads
4. Understand what happened

### 4. Audit Trail 📝
- Who created what product?
- When was the order placed?
- What was the exact price at that time?
- **All answers are in the event store!**

---

## 🧪 Testing Commands

### Via PowerShell

```powershell
# 1. Get event store statistics
Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/stats" | 
  Select-Object -ExpandProperty Content | ConvertFrom-Json

# 2. Get recent events
Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/recent?limit=10" | 
  Select-Object -ExpandProperty Content | ConvertFrom-Json | 
  Format-Table global_index, payload_type, time_stamp

# 3. Get events for specific product
$productId = "110ea781-c809-4765-8aa3-a647763075d0"  # Use actual ID
Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/aggregate/$productId" | 
  Select-Object -ExpandProperty Content | ConvertFrom-Json

# 4. Get all ProductCreatedEvents
Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/type/ProductCreatedEvent" | 
  Select-Object -ExpandProperty Content | ConvertFrom-Json
```

### Via Browser (Easiest!)

Just open the **🔄 Event Replay** tab in your dashboard at http://localhost:3030

---

## 🎓 What to Tell Your Teacher

**"We implemented Event Sourcing with Axon Framework where:"**

1. **All state changes are stored as immutable events** in an event store (MySQL)
2. **Current state is calculated** by replaying events from the event store
3. **Event Replay Dashboard** allows viewing, filtering, and analyzing all events
4. **Complete audit trail** of everything that happened in the system
5. **Time-travel capability** to see system state at any point in history
6. **Event-driven architecture** where services communicate via events (RabbitMQ)

**This is NOT just logging** - events are the **source of truth** for rebuilding application state!

---

## 🎉 Summary

**Event Sourcing** = Store events (changes), not state (results)
**Event Replay** = Play events again to rebuild state
**Event Store** = Database of all events (domain_event_entry table)
**Event Replay Dashboard** = UI to view, filter, and analyze events

**You now have a complete Event Sourcing system with Event Replay capabilities!** 🚀
