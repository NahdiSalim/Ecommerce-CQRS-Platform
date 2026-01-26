# 🧪 Complete Testing Guide - Event-Driven E-Commerce Platform

## 📋 Pre-Test Checklist

First, verify all services are running:

```powershell
docker ps --format "table {{.Names}}\t{{.Status}}"
```

**All services should show "healthy":**
- ✅ products-service
- ✅ orders-service
- ✅ payments-service
- ✅ notifications-service
- ✅ api-gateway
- ✅ rabbitmq
- ✅ mysql

---

## 🎯 Complete End-to-End Test Flow

### Step 1: Access the Dashboard
1. Open your browser: **http://localhost:3030**
2. You should see 5 tabs:
   - 📦 Products
   - 📋 Orders
   - 💳 Payments
   - 🔔 Notifications
   - 🔄 Event Replay ← **NEW!**

---

### Step 2: Test Event Replay Dashboard First

**Purpose:** See the event store (heart of Event Sourcing!)

1. Click **🔄 Event Replay** tab
2. You should see:
   - **Recent Events button** (default view)
   - **All Events button**
   - **Statistics button**

3. Click **📊 Statistics** to see:
   - Total Events in the system
   - Total Aggregates
   - Events breakdown by type

4. Click **📅 Recent Events** to see:
   - List of all recent events from the event store
   - Each event shows:
     - Index number
     - Event type (ProductCreatedEvent, OrderCreatedEvent, etc.)
     - Aggregate ID
     - Sequence number
     - Timestamp

5. Click **👁️ View Details** on any event to see:
   - Complete event payload (JSON)
   - All metadata
   - Event identifier
   - Full aggregate information

**This is Event Sourcing in action!** Every state change is stored as an event.

---

### Step 3: Test Product Creation with Events

1. Go to **📦 Products** tab
2. Click **➕ Add Product**
3. Fill in:
   - Name: `Gaming Laptop`
   - Description: `High-end gaming laptop`
   - Price: `1999.99`
   - Stock: `10`
4. Click **Create Product**

**✅ Success!** Now watch what happens:

5. Go to **🔄 Event Replay** tab
   - Click **🔄 Refresh**
   - You should see a **NEW ProductCreatedEvent** at the top!
   - Click **👁️ View Details** to see the event payload

6. Go to **🔔 Notifications** tab
   - Click **🔄 Refresh**
   - You should see a notification:
     - Type: **PRODUCT_CREATED**
     - Subject: "New Product Added"
     - Message: "Product 'Gaming Laptop' has been created..."
     - Status: **SENT**

**🎉 This proves the complete flow works:**
```
Product Creation → CQRS Command → ProductAggregate
    ↓
ProductCreatedEvent stored in Event Store
    ↓
ProductProjection handles event → Updates read model
    ↓
Publishes to RabbitMQ → ecommerce.exchange
    ↓
Notifications Service receives message
    ↓
Creates & saves notification
```

---

### Step 4: Test Order Creation with Multiple Events

1. Go to **📋 Orders** tab
2. Click **➕ Create Order**
3. Fill in:
   - Customer ID: `customer-test-001`
   - Select the Gaming Laptop from dropdown
   - Quantity: `2`
4. Click **Create Order**

**What happens behind the scenes:**

5. Go to **🔄 Event Replay** tab → **🔄 Refresh**
   - You should see **TWO new events**:
     1. **OrderCreatedEvent** (Order was created)
     2. **StockReservedEvent** (Stock was reduced from 10 to 8)

6. Go to **🔔 Notifications** tab → **🔄 Refresh**
   - You should see a **NEW notification**:
     - Type: **ORDER_CREATED**
     - Recipient: `customer-test-001`
     - Message about the order

7. Back to **📦 Products** tab → **🔄 Refresh**
   - Gaming Laptop stock should now be **8** (was 10, reserved 2)

**This shows Event Sourcing!** The stock change was captured as an event.

---

### Step 5: Test Order Status Updates

1. In **📋 Orders** tab, find your order
2. Click **✅ Confirm** button
3. Then click **✔️ Complete** button

**What's happening:**

4. Go to **🔄 Event Replay** → **🔄 Refresh**
   - You should see **TWO new OrderStatusUpdatedEvent**:
     - PENDING → CONFIRMED
     - CONFIRMED → COMPLETED

5. Go to **🔔 Notifications** → **🔄 Refresh**
   - You should see **TWO new notifications** about status changes!

---

### Step 6: Test Payment Processing

1. Go to **💳 Payments** tab
2. Click **➕ Process Payment**
3. Select your order from dropdown
4. Choose payment method
5. Click **Process Payment**

**Expected results:**

6. **🔄 Event Replay** tab:
   - New **PaymentValidatedEvent** appears

7. **🔔 Notifications** tab:
   - New notification: **PAYMENT_COMPLETED**
   - Shows payment amount and method

---

## 🔍 Understanding Event Replay

### What is the Event Store?

The event store is a database table (`domain_event_entry`) that stores **every single event** that ever happened:

```sql
-- View events directly in MySQL
SELECT 
  global_index,
  payload_type,
  aggregate_identifier,
  time_stamp,
  payload
FROM domain_event_entry
ORDER BY global_index DESC
LIMIT 10;
```

### Why is this powerful?

1. **Audit Trail** - Know exactly what happened and when
2. **Debugging** - Replay events to reproduce bugs
3. **Time Travel** - See system state at any point in history
4. **Rebuild** - Recreate read models from events
5. **Analytics** - Analyze user behavior from events

### Event Replay Process

```
Event Store (MySQL)
    ↓
Read all ProductCreatedEvents
    ↓
Replay them in order
    ↓
Rebuild the products read model
    ↓
Current state recreated!
```

---

## 🧪 Advanced Testing

### Test Event Store Statistics

**Via API:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/stats" | Select-Object -ExpandProperty Content | ConvertFrom-Json | Format-List
```

**Expected output:**
```json
{
  "totalEvents": 150,
  "totalAggregates": 45,
  "eventsByType": [
    {"payload_type": "ProductCreatedEvent", "count": 25},
    {"payload_type": "OrderCreatedEvent", "count": 50},
    {"payload_type": "PaymentValidatedEvent", "count": 40},
    ...
  ]
}
```

### Test Recent Events

**Via API:**
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/recent?limit=10"
$response.Content | ConvertFrom-Json | Format-Table global_index, payload_type, time_stamp
```

### Test Events for Specific Product

**Get a product ID first:**
```powershell
$products = Invoke-WebRequest -Uri "http://localhost:8080/api/cqrs/products" | ConvertFrom-Json
$productId = $products[0].productId
Write-Host "Testing events for product: $productId"

# Get all events for this product
Invoke-WebRequest -Uri "http://localhost:8080/api/events/store/aggregate/$productId" | ConvertFrom-Json
```

This shows **complete history** of that product!

---

## 📊 Verify Notifications are Working

### Check Notifications Service Logs

```powershell
docker logs notifications-service --tail 50 | Select-String -Pattern "Received|Sending notification"
```

**You should see:**
```
📧 Received product notification: PRODUCT_CREATED
🔔 Sending notification to admin: New Product Added
✅ Notification sent successfully: New Product Added

📧 Received order notification: ORDER_CREATED
🔔 Sending notification to customer-test-001: Order Confirmed
✅ Notification sent successfully: Order Confirmed
```

### Check Products Service Publishing

```powershell
docker logs products-service --tail 30 | Select-String -Pattern "Published"
```

**You should see:**
```
📤 Published PRODUCT_CREATED event for: Gaming Laptop
```

### Check RabbitMQ Queues

**RabbitMQ Management UI:**
- Open: http://localhost:15672
- Login: `guest` / `guest`
- Go to **Queues** tab
- You should see messages flowing through:
  - `order.notifications`
  - `payment.notifications`
  - `product.notifications`

---

## ✅ Success Criteria

Your system is working correctly if:

1. **✅ Event Replay Dashboard** shows all events in real-time
2. **✅ Notifications** appear for each action (create product, order, payment)
3. **✅ Event Store** grows with each action
4. **✅ Statistics** show event counts
5. **✅ Event Details** show complete JSON payloads
6. **✅ RabbitMQ** shows message throughput

---

## 🎯 What Each Component Tests

| Test Action | Events Created | Notifications Sent | What It Proves |
|-------------|----------------|-------------------|----------------|
| **Create Product** | ProductCreatedEvent | 1 notification | CQRS + Event Sourcing + RabbitMQ |
| **Create Order** | OrderCreatedEvent<br>StockReservedEvent | 1 notification | Saga pattern + Event chain |
| **Update Order Status** | OrderStatusUpdatedEvent | 1 per status change | Event-driven state changes |
| **Process Payment** | PaymentValidatedEvent | 1 notification | Cross-service events |

---

## 🐛 Troubleshooting

### No events showing in Event Replay?
```powershell
# Check if events are in database
docker exec mysql mysql -uroot -prootpassword -e "SELECT COUNT(*) FROM products_db.domain_event_entry;"
```

### No notifications appearing?
```powershell
# Check RabbitMQ connections
docker logs notifications-service | Select-String "RabbitMQ|connection"

# Check if messages are in queues
# Visit: http://localhost:15672 → Queues tab
```

### Events not publishing?
```powershell
# Check products service logs
docker logs products-service | Select-String "Published|RabbitMQ"
```

---

## 🎓 Demonstrating to Your Teacher

### 1. Show Event Sourcing (Most Important!)
- Open **Event Replay** dashboard
- Show the event store with all historical events
- Click on an event to show the complete payload
- Explain: "Every state change is stored as an immutable event"

### 2. Show CQRS Pattern
- Show **Products** page (Command side - create/update)
- Show **Event Replay** (Query side - read events)
- Explain: "Separate models for reads and writes"

### 3. Show Event-Driven Architecture
- Create a product
- Immediately show **Notifications** tab
- Show the notification that was triggered
- Explain: "Services communicate via events, not direct calls"

### 4. Show the Complete Flow
```
1. Create Product → Event Replay shows ProductCreatedEvent
2. Create Order → Event Replay shows OrderCreatedEvent + StockReservedEvent
3. Process Payment → Event Replay shows PaymentValidatedEvent
4. Check Notifications → All events triggered notifications
```

**This demonstrates:**
- ✅ Microservices
- ✅ DDD (4 bounded contexts)
- ✅ CQRS (separate commands/queries)
- ✅ Event Sourcing (events in event store)
- ✅ Axon Framework
- ✅ RabbitMQ (async messaging)
- ✅ Docker

---

## 🚀 Ready to Test?

Start with the **Event Replay** tab to see your event store, then create a product and watch the events appear in real-time!
