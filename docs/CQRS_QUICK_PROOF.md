# ⚡ CQRS Quick Proof - Cheat Sheet

## 🎯 If Teacher Asks: "Are you using CQRS?"

### Show These 3 Files (in order):

#### 1️⃣ Controller - Shows BOTH Gateways

**File:** `services/products-service/src/main/java/com/ecommerce/products/controller/ProductCQRSController.java`

**Point out:**
```java
private final CommandGateway commandGateway;  // ← WRITE
private final QueryGateway queryGateway;      // ← READ
```

**Say:** "I use two separate gateways - CommandGateway for writes, QueryGateway for reads"

---

#### 2️⃣ Aggregate - Handles COMMANDS

**File:** `services/products-service/src/main/java/com/ecommerce/products/aggregate/ProductAggregate.java`

**Point out:**
```java
@CommandHandler  // ← WRITE SIDE
public ProductAggregate(CreateProductCommand command) {
    // Business rules + validation
    apply(new ProductCreatedEvent(...));
}
```

**Say:** "Aggregates handle commands - this is my WRITE MODEL"

---

#### 3️⃣ Projection - Handles QUERIES

**File:** `services/products-service/src/main/java/com/ecommerce/products/projection/ProductProjection.java`

**Point out:**
```java
@QueryHandler  // ← READ SIDE
public List<Product> handle(GetAllProductsQuery query) {
    return productRepository.findAll();  // Just reads, no logic
}
```

**Say:** "Projections handle queries - this is my READ MODEL"

---

## 📁 Folder Structure Proof

```
products-service/
├── command/              ← COMMANDS (Write)
│   ├── CreateProductCommand.java
│   ├── UpdateStockCommand.java
│   └── DeleteProductCommand.java
├── query/                ← QUERIES (Read)
│   ├── GetAllProductsQuery.java
│   └── GetProductByIdQuery.java
├── aggregate/            ← WRITE MODEL
│   └── ProductAggregate.java  (@CommandHandler)
└── projection/           ← READ MODEL
    └── ProductProjection.java (@QueryHandler)
```

---

## ✅ CQRS Checklist

| Element | Evidence | Location |
|---------|----------|----------|
| Separate Commands | ✅ | `command/` package |
| Separate Queries | ✅ | `query/` package |
| CommandGateway | ✅ | Line 33 in `ProductCQRSController.java` |
| QueryGateway | ✅ | Line 34 in `ProductCQRSController.java` |
| @CommandHandler | ✅ | Line 30, 54, 73 in `ProductAggregate.java` |
| @QueryHandler | ✅ | Line 68, 74 in `ProductProjection.java` |
| Write Model | ✅ | `ProductAggregate.java` |
| Read Model | ✅ | `Product.java` entity |

---

## 🎬 Live Demo (30 seconds)

1. Open dashboard: http://localhost:3030
2. **Create product** → Say: "This sends CreateProductCommand via CommandGateway"
3. **View products** → Say: "This sends GetAllProductsQuery via QueryGateway"
4. Open **Event Replay** → Say: "Commands create events, projections update read model"

---

## 💬 One-Sentence Answer

**Teacher:** "Are you using CQRS?"

**You:** "Yes, I separate write operations through CommandGateway and @CommandHandler in aggregates, from read operations through QueryGateway and @QueryHandler in projections - this is visible in my ProductCQRSController, ProductAggregate, and ProductProjection classes."

---

## 🎨 Quick Diagram (Draw on whiteboard)

```
Write Side              Read Side
─────────              ─────────
Command               Query
  ↓                     ↓
CommandGateway        QueryGateway
  ↓                     ↓
@CommandHandler       @QueryHandler
  ↓                     ↓
Aggregate             Projection
  ↓                     ↓
Event                 Database
  ↓                     ↑
Event Store ──────────┘
```

---

## 🔑 Key Phrases to Use

✅ "Separate responsibilities"  
✅ "CommandGateway for writes, QueryGateway for reads"  
✅ "Optimized read and write models"  
✅ "Axon Framework implements CQRS"  
✅ "Event-driven synchronization"

---

## 📱 Quick Search Commands

```powershell
# Show all command handlers
Select-String "@CommandHandler" services/products-service/src -Recurse

# Show all query handlers
Select-String "@QueryHandler" services/products-service/src -Recurse
```

---

**Print this page and keep it handy during presentation!** 📄
