# 🚀 API Gateway Testing Guide

## ✅ Gateway Status: WORKING (Verified via PowerShell)

The API Gateway is running successfully in Docker and routing requests correctly to all microservices.

---

## 📋 Testing Strategy

| Tool | Use Case |
|------|----------|
| **Swagger UI** | Test individual services directly (ports 8081, 8082, 8083) |
| **Postman / PowerShell** | Test API Gateway routing (port 8080) |
| **Production** | All requests go through Gateway (port 8080) |

**Why?** Swagger UI has browser CORS limitations when calling cross-origin APIs. Direct service access works fine in Swagger. For Gateway testing, use Postman or command-line tools.

---

## 🧪 Test API Gateway with PowerShell

### Products Service (via Gateway)

```powershell
# GET all products
Invoke-WebRequest -Uri "http://localhost:8080/api/products" -UseBasicParsing | Select-Object StatusCode, Content

# POST new product
$body = @{
    name = "Test Product"
    description = "Testing via Gateway"
    price = 99.99
    availableStock = 100
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/products" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
```

### Orders Service (via Gateway)

```powershell
# GET all orders
Invoke-WebRequest -Uri "http://localhost:8080/api/orders" -UseBasicParsing | Select-Object StatusCode, Content

# POST new order
$body = @{
    customerId = "customer-001"
    productId = "YOUR-PRODUCT-ID-HERE"
    quantity = 2
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/orders" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
```

### Payments Service (via Gateway)

```powershell
# GET all payments
Invoke-WebRequest -Uri "http://localhost:8080/api/payments" -UseBasicParsing | Select-Object StatusCode, Content

# POST new payment
$body = @{
    orderId = "YOUR-ORDER-ID-HERE"
    customerId = "customer-001"
    amount = 199.98
    paymentMethod = "CREDIT_CARD"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/payments" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
```

---

## 📮 Test API Gateway with Postman

### Import Collection

Create a new Postman Collection with these requests:

#### 1. **GET Products (via Gateway)**
- Method: `GET`
- URL: `http://localhost:8080/api/products`

#### 2. **POST Product (via Gateway)**
- Method: `POST`
- URL: `http://localhost:8080/api/products`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "name": "MacBook Pro M4",
  "description": "Latest model",
  "price": 3999.99,
  "availableStock": 50
}
```

#### 3. **GET Orders (via Gateway)**
- Method: `GET`
- URL: `http://localhost:8080/api/orders`

#### 4. **POST Order (via Gateway)**
- Method: `POST`
- URL: `http://localhost:8080/api/orders`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "customerId": "customer-john",
  "productId": "PASTE-PRODUCT-ID-HERE",
  "quantity": 3
}
```

#### 5. **GET Payments (via Gateway)**
- Method: `GET`
- URL: `http://localhost:8080/api/payments`

#### 6. **POST Payment (via Gateway)**
- Method: `POST`
- URL: `http://localhost:8080/api/payments`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "orderId": "PASTE-ORDER-ID-HERE",
  "customerId": "customer-john",
  "amount": 11999.97,
  "paymentMethod": "CREDIT_CARD"
}
```

---

## 🎯 Full Test Flow (via Gateway)

### Step 1: Create a Product
```powershell
$body = @{
    name = "iPhone 15 Pro"
    description = "1TB, Titanium Blue"
    price = 1499.99
    availableStock = 25
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/products" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
$product = $response.Content | ConvertFrom-Json
Write-Host "Product ID: $($product.productId)"
```

### Step 2: Create an Order
```powershell
$body = @{
    customerId = "customer-alice"
    productId = "PASTE-PRODUCT-ID-FROM-STEP-1"
    quantity = 2
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/orders" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
$order = $response.Content | ConvertFrom-Json
Write-Host "Order ID: $($order.orderId)"
```

### Step 3: Create a Payment
```powershell
$body = @{
    orderId = "PASTE-ORDER-ID-FROM-STEP-2"
    customerId = "customer-alice"
    amount = 2999.98
    paymentMethod = "CREDIT_CARD"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/payments" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
$payment = $response.Content | ConvertFrom-Json
Write-Host "Payment ID: $($payment.paymentId)"
```

---

## ✅ Verified Results

**Gateway Routing Tests (Completed Successfully):**

- ✅ Products Service: `http://localhost:8080/api/products` → Status 200
- ✅ Orders Service: `http://localhost:8080/api/orders` → Status 200
- ✅ Payments Service: `http://localhost:8080/api/payments` → Status 200

**Infrastructure Status:**
- ✅ Config Server (Docker): Port 8888 - Healthy
- ✅ Eureka Server (Docker): Port 8761 - Healthy
- ✅ API Gateway (Docker): Port 8080 - Healthy
- ✅ Services Registered: Products, Orders, Payments, API-Gateway

---

## 🔗 Service URLs

| Service | Direct Access (Swagger) | API Gateway | Eureka Dashboard |
|---------|------------------------|-------------|------------------|
| **Products** | http://localhost:8081/swagger-ui.html | http://localhost:8080/api/products | ✅ Registered |
| **Orders** | http://localhost:8082/swagger-ui.html | http://localhost:8080/api/orders | ✅ Registered |
| **Payments** | http://localhost:8083/swagger-ui.html | http://localhost:8080/api/payments | ✅ Registered |
| **Eureka Dashboard** | - | - | http://localhost:8761 |

---

## 📝 Notes

1. **Swagger UI Testing**: Use direct service URLs (8081, 8082, 8083) in Swagger for easy testing
2. **Gateway Testing**: Use Postman or PowerShell commands to test Gateway routing
3. **Production Usage**: All client applications should use the Gateway URL (port 8080)
4. **CORS**: Gateway has CORS configured for `localhost:*` (development only)

---

## 🚀 Next Steps

1. ✅ Infrastructure containerized (Config, Eureka, Gateway)
2. ⏳ Containerize Products Service
3. ⏳ Containerize Orders Service
4. ⏳ Containerize Payments Service
5. ⏳ Complete CQRS implementation
6. ⏳ Implement Saga Pattern
