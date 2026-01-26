# Testing Guide - E-Commerce Microservices Platform

## 🎯 How to Test the Services

### **1. Direct Service Testing (Recommended for Development)**

Each microservice has its own Swagger UI for easy testing:

#### **Products Service**
- **URL**: http://localhost:8081/swagger-ui.html
- **Port**: 8081
- **Endpoints**:
  - `GET /products` - List all products
  - `POST /products` - Create a new product
  - `GET /products/{id}` - Get product by ID
  - `PUT /products/{id}` - Update product
  - `DELETE /products/{id}` - Delete product

**Example - Create Product:**
```json
POST http://localhost:8081/products
{
  "name": "iPhone 15 Pro",
  "description": "Latest Apple smartphone",
  "price": 999.99,
  "availableStock": 50
}
```

---

#### **Orders Service**
- **URL**: http://localhost:8082/swagger-ui.html
- **Port**: 8082
- **Endpoints**:
  - `GET /orders` - List all orders
  - `POST /orders` - Create a new order (calls Products Service)
  - `GET /orders/{id}` - Get order by ID
  - `GET /orders/customer/{customerId}` - Get orders by customer
  - `PATCH /orders/{id}/status` - Update order status

**Example - Create Order:**
```json
POST http://localhost:8082/orders
{
  "customerId": "customer-001",
  "productId": "PRODUCT_ID_FROM_PRODUCTS_SERVICE",
  "quantity": 2
}
```

**Note**: This endpoint demonstrates **service-to-service communication**! The Orders Service will:
1. Call Products Service via Eureka to get product details
2. Verify stock availability
3. Calculate total price
4. Create the order

---

#### **Payments Service**
- **URL**: http://localhost:8083/swagger-ui.html
- **Port**: 8083
- **Endpoints**:
  - `GET /payments` - List all payments
  - `POST /payments` - Process a payment (calls Orders Service)
  - `GET /payments/{id}` - Get payment by ID
  - `GET /payments/order/{orderId}` - Get payment by order ID
  - `GET /payments/customer/{customerId}` - Get payments by customer
  - `POST /payments/{id}/refund` - Refund a payment

**Example - Process Payment:**
```json
POST http://localhost:8083/payments
{
  "orderId": "ORDER_ID_FROM_ORDERS_SERVICE",
  "customerId": "customer-001",
  "amount": 1999.98,
  "paymentMethod": "CREDIT_CARD"
}
```

**Note**: This demonstrates the **complete service chain**! Payments Service will:
1. Call Orders Service via Eureka to verify the order exists
2. Verify the payment amount matches the order total
3. Simulate payment processing (90% success rate)
4. Save the payment record

---

### **2. API Gateway Testing (Production Entry Point)**

The API Gateway is the **single entry point** for all services:

- **Gateway URL**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761

#### **Gateway Routes:**

**Products via Gateway:**
```bash
GET    http://localhost:8080/api/products
POST   http://localhost:8080/api/products
GET    http://localhost:8080/api/products/{id}
PUT    http://localhost:8080/api/products/{id}
DELETE http://localhost:8080/api/products/{id}
```

**Orders via Gateway:**
```bash
GET   http://localhost:8080/api/orders
POST  http://localhost:8080/api/orders
GET   http://localhost:8080/api/orders/{id}
```

**Payments via Gateway:**
```bash
GET  http://localhost:8080/api/payments
POST http://localhost:8080/api/payments
GET  http://localhost:8080/api/payments/{id}
POST http://localhost:8080/api/payments/{id}/refund
```

**Example - Test Gateway with Browser:**
- Open: http://localhost:8080/api/products
- You should see the products list as JSON

---

### **3. Service Discovery (Eureka)**

Check which services are registered:

- **URL**: http://localhost:8761
- **Expected Services**:
  - API-GATEWAY
  - PRODUCTS-SERVICE
  - ORDERS-SERVICE

---

## 🔄 Testing Service-to-Service Communication

### **Scenario: Complete Purchase Flow (Products → Orders → Payments)**

1. **Create a Product** (via Products Service):
```bash
POST http://localhost:8081/products
{
  "name": "Laptop",
  "description": "Gaming laptop",
  "price": 1499.99,
  "availableStock": 10
}
```
Response: `{ "productId": "abc-123", ... }`

2. **Create an Order** (via Orders Service):
```bash
POST http://localhost:8082/orders
{
  "customerId": "customer-001",
  "productId": "abc-123",
  "quantity": 2
}
```

3. **Check the logs** - You'll see:
```
INFO c.e.orders.service.OrderService : Calling Products Service for product: abc-123
INFO c.e.orders.service.OrderService : Order created: ORDER_ID for product: Laptop
```

This proves **Eureka-based service discovery** is working! 🎉

4. **Process Payment** (via Payments Service):
```bash
POST http://localhost:8083/payments
{
  "orderId": "ORDER_ID_FROM_STEP_2",
  "customerId": "customer-001",
  "amount": 2999.98,
  "paymentMethod": "CREDIT_CARD"
}
```

5. **Check the logs** - You'll see:
```
INFO c.e.payments.service.PaymentService : Verifying order: ORDER_ID
INFO c.e.payments.service.PaymentService : Payment succeeded: PAYMENT_ID for order: ORDER_ID
```

**🎉 Complete microservices chain: Products → Orders → Payments via Eureka!**

---

## 🛠️ Testing Tools

### **Option 1: Swagger UI (Easiest)**
- Products: http://localhost:8081/swagger-ui.html
- Orders: http://localhost:8082/swagger-ui.html
- Payments: http://localhost:8083/swagger-ui.html

### **Option 2: cURL**
```bash
# Get all products
curl http://localhost:8080/api/products

# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Product","description":"Test","price":99.99,"availableStock":100}'
```

### **Option 3: Browser**
- Just paste URLs directly in your browser for GET requests
- Example: http://localhost:8080/api/products

### **Option 4: Postman/Insomnia**
- Import the endpoints and test away!

---

## ✅ Quick Health Checks

| Service | Health Check URL |
|---------|-----------------|
| Products | http://localhost:8081/actuator/health |
| Orders | http://localhost:8082/actuator/health |
| Payments | http://localhost:8083/actuator/health |
| API Gateway | http://localhost:8080/actuator/health |
| Eureka | http://localhost:8761/actuator/health |

---

## 🎯 Recommended Testing Workflow

1. **Development**: Use direct Swagger UIs (8081, 8082, 8083)
2. **Integration Testing**: Use API Gateway (8080)
3. **Monitoring**: Check Eureka Dashboard (8761)
4. **Full Flow Testing**: Products → Orders → Payments chain

---

## 📝 Notes

- **CORS is enabled** on all services for development
- **Eureka discovery** connects services automatically
- **Circuit breakers** are configured in the Gateway
- All services expose **Prometheus metrics** at `/actuator/prometheus`

---

**That's it! You're ready to test the microservices platform! 🚀**
