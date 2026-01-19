# E-Commerce CQRS Platform

A professional microservices-based e-commerce platform implementing **CQRS** (Command Query Responsibility Segregation), **Event Sourcing**, and **Saga Pattern** using Spring Boot, Axon Framework, and Spring Cloud.

## 📋 Table of Contents

- [Architecture Overview](#architecture-overview)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Branching Strategy](#branching-strategy)
- [Testing with Swagger](#testing-with-swagger)
- [Monitoring and Observability](#monitoring-and-observability)
- [Development Workflow](#development-workflow)

---

## 🏗️ Architecture Overview

### What is CQRS?

**CQRS** separates read and write operations:
- **Commands**: Change state (e.g., CreateProduct, CreateOrder)
- **Queries**: Read state (e.g., GetAllProducts, GetOrderById)

This separation allows independent scaling and optimization of read vs. write workloads.

### What is Event Sourcing?

Instead of storing current state, we store **all events** that led to that state:
- Every change is recorded as an immutable event
- Current state is reconstructed by replaying events
- Provides complete audit trail and time travel debugging

### What is Saga Pattern?

Coordinates distributed transactions across microservices:
- When Order is created → Reserve Stock → Validate Payment → Update Order Status
- If any step fails → Execute compensating transactions (e.g., release reserved stock)

### System Components

```
┌─────────────────┐
│   API Gateway   │  ← Single entry point (Port 8080)
│  (Port 8080)    │
└────────┬────────┘
         │
    ┌────┴────────────────────┐
    │                         │
┌───▼──────┐  ┌──────▼──┐  ┌─▼─────────┐
│ Products │  │ Orders  │  │ Payments  │
│ Service  │  │ Service │  │ Service   │
│  :8081   │  │  :8082  │  │   :8083   │
└────┬─────┘  └────┬────┘  └─────┬─────┘
     │             │              │
     └─────────────┴──────────────┘
                   │
         ┌─────────┴─────────┐
         │                   │
    ┌────▼─────┐      ┌─────▼────┐
    │  Axon    │      │  MySQL   │
    │  Server  │      │          │
    │  :8124   │      │  :3306   │
    └──────────┘      └──────────┘
```

**Infrastructure Services:**
- **Config Server** (8888): Centralized configuration
- **Eureka Server** (8761): Service discovery
- **Axon Server** (8124): Event store and message routing
- **MySQL** (3306): Read model storage
- **Prometheus** (9090): Metrics collection
- **Grafana** (3000): Metrics visualization
- **Zipkin** (9411): Distributed tracing

---

## 🛠️ Technology Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Language** | Java 17 | Core development language |
| **Framework** | Spring Boot 3.2.x | Microservice framework |
| **Cloud** | Spring Cloud 2023.x | Distributed system patterns |
| **CQRS/ES** | Axon Framework 4.9.x | Event sourcing and CQRS |
| **Database** | MySQL 8 | Read model persistence |
| **Service Discovery** | Eureka | Dynamic service registry |
| **API Gateway** | Spring Cloud Gateway | Routing and load balancing |
| **Monitoring** | Prometheus + Grafana | Metrics and dashboards |
| **Tracing** | Zipkin | Distributed tracing |
| **Containerization** | Docker + Docker Compose | Infrastructure orchestration |
| **Documentation** | Swagger/OpenAPI | API documentation |

---

## 📁 Project Structure

```
ecommerce-cqrs-platform/
│
├── infrastructure/              # Infrastructure services
│   ├── config-server/          # Configuration management
│   ├── eureka-server/          # Service discovery
│   ├── api-gateway/            # API Gateway
│   └── docker-compose.yml      # Infrastructure stack
│
├── services/                    # Business microservices
│   ├── products-service/       # Product catalog management
│   ├── orders-service/         # Order processing and sagas
│   └── payments-service/       # Payment validation
│
├── shared/                      # Shared modules
│   └── common-events/          # Domain event contracts
│
├── dashboard/                   # Monitoring dashboards
│   └── event-replay-dashboard/ # Event replay UI (future)
│
├── docs/                        # Documentation
└── postman/                     # API collections
```

### CQRS Structure (Each Microservice)

```
products-service/
├── command/                    # Write side
│   ├── api/
│   │   ├── commands/          # Commands (CreateProduct, etc.)
│   │   ├── aggregate/         # Domain logic and state
│   │   ├── controller/        # Command REST endpoints
│   │   └── dto/               # Request DTOs
│
└── query/                      # Read side
    ├── api/
    │   ├── queries/           # Queries (GetAllProducts, etc.)
    │   ├── projection/        # Event handlers and query handlers
    │   ├── entity/            # JPA entities (read model)
    │   ├── repository/        # Data access
    │   └── controller/        # Query REST endpoints
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17
- Maven 3.8+
- Docker Desktop
- Git

### Step 1: Start Infrastructure

Navigate to the infrastructure directory and start all containers:

```bash
cd infrastructure
docker-compose up -d
```

This starts:
- Axon Server (Event Store)
- MySQL (Databases)
- RabbitMQ (Message Broker)
- Prometheus, Grafana, Zipkin (Observability)

**Verify all containers are healthy:**

```bash
docker-compose ps
```

Wait for all services to show "healthy" status (~30 seconds).

### Step 2: Start Config Server

```bash
cd infrastructure/config-server
mvn spring-boot:run
```

Wait for: `Started ConfigServerApplication`

### Step 3: Start Eureka Server

```bash
cd infrastructure/eureka-server
mvn spring-boot:run
```

Wait for: `Started EurekaServerApplication`

Access Eureka Dashboard: http://localhost:8761

### Step 4: Start API Gateway

```bash
cd infrastructure/api-gateway
mvn spring-boot:run
```

Wait for: `Started ApiGatewayApplication`

### Step 5: Start Microservices

Open 3 separate terminals:

**Terminal 1 - Products Service:**
```bash
cd services/products-service
mvn spring-boot:run
```

**Terminal 2 - Orders Service:**
```bash
cd services/orders-service
mvn spring-boot:run
```

**Terminal 3 - Payments Service:**
```bash
cd services/payments-service
mvn spring-boot:run
```

### Step 6: Verify Everything is Running

Check Eureka: http://localhost:8761
- You should see: PRODUCTS-SERVICE, ORDERS-SERVICE, PAYMENTS-SERVICE registered

---

## 🧪 Testing with Swagger

### Access Swagger UI

Each service has its own Swagger UI:

- **Products Service**: http://localhost:8081/swagger-ui.html
- **Orders Service**: http://localhost:8082/swagger-ui.html
- **Payments Service**: http://localhost:8083/swagger-ui.html

You can also access through API Gateway:
- http://localhost:8080/api/products/swagger-ui.html
- http://localhost:8080/api/orders/swagger-ui.html
- http://localhost:8080/api/payments/swagger-ui.html

### Example API Workflow

#### 1. Create a Product (Command)

**POST** `http://localhost:8080/api/products`

```json
{
  "name": "Laptop Pro 15",
  "description": "High-performance laptop with 16GB RAM",
  "price": 1299.99,
  "initialStock": 50
}
```

Response: `201 Created` with product ID

#### 2. Get All Products (Query)

**GET** `http://localhost:8080/api/products`

Response:
```json
[
  {
    "productId": "abc-123",
    "name": "Laptop Pro 15",
    "description": "High-performance laptop with 16GB RAM",
    "price": 1299.99,
    "availableStock": 50
  }
]
```

#### 3. Create an Order (Command)

**POST** `http://localhost:8080/api/orders`

```json
{
  "customerId": "customer-001",
  "productId": "abc-123",
  "quantity": 2,
  "totalAmount": 2599.98
}
```

Response: `201 Created` with order ID

#### 4. Validate Payment (Command)

**POST** `http://localhost:8080/api/payments/validate`

```json
{
  "orderId": "order-xyz",
  "amount": 2599.98
}
```

#### 5. Get Order Status (Query)

**GET** `http://localhost:8080/api/orders/{orderId}`

---

## 📊 Monitoring and Observability

### Axon Server Dashboard

- **URL**: http://localhost:8024
- **Purpose**: View event store, commands, queries in real-time
- **Features**: Event replay, command tracking, query monitoring

### Prometheus

- **URL**: http://localhost:9090
- **Purpose**: Metrics collection
- **Queries**: 
  - `http_server_requests_seconds_count` - Request count
  - `jvm_memory_used_bytes` - Memory usage

### Grafana

- **URL**: http://localhost:3000
- **Login**: admin / admin
- **Purpose**: Metrics visualization
- **Setup**: 
  1. Add Prometheus data source (http://prometheus:9090)
  2. Import Spring Boot dashboard (ID: 4701)

### Zipkin

- **URL**: http://localhost:9411
- **Purpose**: Distributed tracing
- **View**: Request flows across microservices

---

## 🌿 Branching Strategy

This project uses **Git Flow** for parallel development:

### Branch Structure

```
main                 → Production-ready code (stable releases)
  │
  ├── develop        → Integration branch (default for PRs)
  │     │
  │     ├── infra/setup              → Infrastructure changes
  │     ├── services/products        → Products service development
  │     ├── services/orders          → Orders service development
  │     └── services/payments        → Payments service development
```

### Branch Purpose

| Branch | Purpose | Who Works Here |
|--------|---------|----------------|
| `main` | Production releases | Release manager only |
| `develop` | Integration and testing | All team merges here |
| `infra/*` | Infrastructure changes | DevOps team |
| `services/products` | Products features | Products team |
| `services/orders` | Orders features | Orders team |
| `services/payments` | Payments features | Payments team |

### Workflow

1. **Create feature branch** from `develop`:
   ```bash
   git checkout develop
   git pull origin develop
   git checkout -b services/products/add-product-categories
   ```

2. **Make changes and commit**:
   ```bash
   git add .
   git commit -m "feat: add product categories support"
   ```

3. **Push and create PR** to `develop`:
   ```bash
   git push -u origin services/products/add-product-categories
   ```

4. **After PR approval**, merge to `develop`

5. **Periodically**, `develop` is merged to `main` for releases

### Merge Policy

- ✅ Feature branches → `develop` (requires 1 approval)
- ✅ `develop` → `main` (requires 2 approvals + passing tests)
- ❌ Direct commits to `main` (forbidden)
- ❌ Direct commits to `develop` (use feature branches)

---

## 👥 Development Workflow

### For Teams Working in Parallel

Each team can work independently on their service:

**Products Team:**
```bash
git checkout -b services/products/feature-name develop
# Make changes to services/products-service/
git commit -m "feat: implement feature"
git push origin services/products/feature-name
# Create PR to develop
```

**Orders Team:**
```bash
git checkout -b services/orders/feature-name develop
# Make changes to services/orders-service/
git commit -m "feat: implement feature"
git push origin services/orders/feature-name
# Create PR to develop
```

### Sharing Changes Through Events

Teams coordinate through **shared events** in `shared/common-events`:

1. **Propose new event**: Create PR with new event class
2. **Review by all teams**: Ensure event structure works for everyone
3. **Merge to develop**: Event becomes available to all services
4. **Implement handlers**: Each team adds event handlers in their service

---

## 📝 Commit Message Convention

Follow conventional commits:

- `feat:` - New feature
- `fix:` - Bug fix
- `refactor:` - Code refactoring
- `docs:` - Documentation changes
- `test:` - Test additions
- `chore:` - Build/config changes

Examples:
```
feat: add product search by category
fix: resolve stock reservation race condition
refactor: extract payment validation logic
docs: update API documentation for orders endpoint
```

---

## 🔐 Environment Variables

For production, externalize sensitive configuration:

```bash
# Database
DB_HOST=mysql
DB_PORT=3306
DB_USERNAME=root
DB_PASSWORD=<secure-password>

# Axon Server
AXON_SERVER_HOSTNAME=axon-server
AXON_SERVER_PORT=8124

# Service Discovery
EUREKA_URL=http://eureka-server:8761/eureka
```

---

## 📚 Additional Resources

### Learning Resources

- [Axon Framework Documentation](https://docs.axoniq.io/)
- [CQRS Pattern](https://martinfowler.com/bliki/CQRS.html)
- [Event Sourcing](https://martinfowler.com/eaaDev/EventSourcing.html)
- [Saga Pattern](https://microservices.io/patterns/data/saga.html)

### Project Links

- **Axon Server Dashboard**: http://localhost:8024
- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **Grafana**: http://localhost:3000
- **Prometheus**: http://localhost:9090
- **Zipkin**: http://localhost:9411

---

## 🐛 Troubleshooting

### Service won't start

**Problem**: "Connection refused to Eureka"
**Solution**: Make sure Eureka is running first (Step 3)

**Problem**: "Cannot connect to Axon Server"
**Solution**: Check Docker containers: `docker-compose ps`

### Database errors

**Problem**: "Unknown database"
**Solution**: Restart MySQL container to run init scripts:
```bash
docker-compose restart mysql
```

### Port conflicts

**Problem**: "Port 8080 already in use"
**Solution**: Find and kill the process:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

---

## 📞 Support

For questions or issues:
1. Check existing documentation
2. Review Axon Server dashboard for event/command errors
3. Check service logs for stack traces
4. Consult team lead or architect

---

## 📄 License

This project is part of an enterprise e-commerce platform.

---

**Happy Coding! 🚀**
