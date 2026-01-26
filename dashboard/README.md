# 🛍️ E-Commerce Dashboard - Simple HTML/CSS/JS

Beautiful, responsive dashboard for managing your e-commerce microservices platform.

## ✨ **NO BUILD TOOLS NEEDED!**

This is a pure HTML/CSS/JavaScript dashboard - just open `index.html` in your browser!

---

## 🚀 Quick Start

### Option 1: Double-Click (Simplest)
1. Navigate to: `C:\Users\Lord\Desktop\Projet\dashboard`
2. **Double-click `index.html`**
3. Dashboard opens in your default browser! ✅

### Option 2: Python Server (Recommended for better CORS)
```powershell
cd C:\Users\Lord\Desktop\Projet\dashboard
python -m http.server 3000
```
Then open: **http://localhost:3000**

### Option 3: PHP Server
```powershell
cd C:\Users\Lord\Desktop\Projet\dashboard
php -S localhost:3000
```

---

## ✅ Prerequisites

- API Gateway running on **port 8080**
- All microservices running and registered with Eureka
- Products, Orders, Payments services up

---

## 🎨 Features

### 📦 Products Management
- ✅ View all products
- ✅ Create new products (name, description, price, stock)
- ✅ Delete products
- ✅ Color-coded stock indicators (green > 10, yellow ≤ 10)

### 📋 Orders Management
- ✅ View all orders
- ✅ Create new orders (select from products)
- ✅ Update order status: Pending → Confirmed → Completed
- ✅ Cancel pending orders

### 💳 Payments Management
- ✅ View all payments
- ✅ Process payments for orders
- ✅ Multiple payment methods (Credit Card, Debit Card, PayPal, Bank Transfer)
- ✅ Auto-fill customer and amount from selected order

---

## 🏗️ Architecture

```
Dashboard (localhost:3000 or file://)
    ↓ HTTP Requests
API Gateway (localhost:8080)
    ↓ Load Balancing
├── Products Service (localhost:8081)
├── Orders Service (localhost:8082)
└── Payments Service (localhost:8083)
        ↓ Service Discovery
    Eureka Server (localhost:8761)
```

**ALL API calls go through the Gateway at `http://localhost:8080/api`**

---

## 🎯 Test Flow

1. **Create a Product**
   - Open dashboard
   - Go to Products tab
   - Click "➕ Add Product"
   - Fill form: Name, Description, Price, Stock
   - Click "Create Product"

2. **Create an Order**
   - Go to Orders tab
   - Click "➕ Create Order"
   - Enter Customer ID (e.g., `customer-001`)
   - Select product from dropdown
   - Enter quantity
   - Click "Create Order"

3. **Process Payment**
   - Go to Payments tab
   - Click "➕ Process Payment"
   - Select the order you just created
   - Customer ID and amount will auto-fill
   - Select payment method
   - Click "Process Payment"

4. **Update Order Status**
   - Go back to Orders tab
   - Click "✅ Confirm" on a pending order
   - Then "✔️ Complete" to finish the order

---

## 🎨 Design Features

- ✅ Gradient purple background
- ✅ Modern card-based UI
- ✅ Smooth animations
- ✅ Color-coded badges (green/yellow/red)
- ✅ Hover effects
- ✅ Responsive (mobile-friendly)
- ✅ Loading states
- ✅ Empty states with messages

---

## 🔧 Tech Stack

- **HTML5** - Structure
- **CSS3** - Styling (no frameworks!)
- **Vanilla JavaScript** - Logic (no libraries!)
- **Fetch API** - HTTP requests

---

## ⚠️ CORS Note

If you see CORS errors when opening `index.html` directly:
1. Use a local server (Python/PHP commands above)
2. Or install a browser extension like "CORS Unblock"
3. Or configure your API Gateway CORS (already done!)

---

## ✅ Troubleshooting

**Problem: "Failed to load products/orders/payments"**
- ✅ Check API Gateway is running: `docker ps` (look for api-gateway)
- ✅ Check services are registered: http://localhost:8761
- ✅ Test Gateway directly: `http://localhost:8080/api/products`

**Problem: CORS errors**
- ✅ Use a local server instead of opening file directly
- ✅ API Gateway CORS is configured for `localhost:*`

**Problem: Nothing shows up**
- ✅ Open browser console (F12) to see errors
- ✅ Make sure you're using the correct URL

---

## 📂 File Structure

```
dashboard/
├── index.html    # Main HTML file
├── styles.css    # All styling
├── app.js        # All JavaScript logic
└── README.md     # This file
```

**Total size: ~15KB - Super lightweight!** 🚀

---

## 🌟 Benefits

1. ✅ **No Node.js required** - Works immediately
2. ✅ **No dependencies** - Pure HTML/CSS/JS
3. ✅ **No build process** - Just open and use
4. ✅ **Fast** - Loads instantly
5. ✅ **Simple** - Easy to understand and modify
6. ✅ **Production-ready** - Shows full microservices flow

---

**Enjoy your beautiful dashboard!** 🎉
