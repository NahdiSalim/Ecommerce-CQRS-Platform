// API Gateway Base URL
const API_BASE = 'http://localhost:8080/api';

// Global data
let productsData = [];
let ordersData = [];
let paymentsData = [];

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    loadProducts();
});

// Tab Management
function showTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.section').forEach(section => section.style.display = 'none');
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    
    // Show selected tab
    document.getElementById(`${tabName}-tab`).style.display = 'block';
    event.target.classList.add('active');
    
    // Load data for the tab
    if (tabName === 'products') loadProducts();
    if (tabName === 'orders') loadOrders();
    if (tabName === 'payments') loadPayments();
}

// ========== PRODUCTS ==========

function toggleProductForm() {
    const form = document.getElementById('product-form');
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
}

async function loadProducts() {
    const loading = document.getElementById('products-loading');
    const empty = document.getElementById('products-empty');
    const table = document.getElementById('products-table');
    
    loading.style.display = 'block';
    empty.style.display = 'none';
    table.style.display = 'none';
    
    try {
        const response = await fetch(`${API_BASE}/products`);
        productsData = await response.json();
        
        loading.style.display = 'none';
        
        if (productsData.length === 0) {
            empty.style.display = 'block';
        } else {
            table.style.display = 'table';
            renderProducts();
        }
    } catch (error) {
        console.error('Error loading products:', error);
        loading.innerHTML = '<p style="color: red;">Failed to load products. Is the API Gateway running?</p>';
    }
}

function renderProducts() {
    const tbody = document.getElementById('products-tbody');
    tbody.innerHTML = productsData.map(product => `
        <tr>
            <td><strong>${product.name}</strong></td>
            <td>${product.description}</td>
            <td>$${product.price?.toFixed(2) || '0.00'}</td>
            <td>
                <span class="badge ${product.availableStock > 10 ? 'badge-success' : 'badge-warning'}">
                    ${product.availableStock || 0} units
                </span>
            </td>
            <td>
                <button class="btn btn-danger btn-sm" onclick="deleteProduct('${product.productId}')">
                    🗑️ Delete
                </button>
            </td>
        </tr>
    `).join('');
}

async function createProduct(event) {
    event.preventDefault();
    
    const data = {
        name: document.getElementById('product-name').value,
        description: document.getElementById('product-description').value,
        price: parseFloat(document.getElementById('product-price').value),
        availableStock: parseInt(document.getElementById('product-stock').value)
    };
    
    try {
        const response = await fetch(`${API_BASE}/products`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            alert('✅ Product created successfully!');
            event.target.reset();
            toggleProductForm();
            loadProducts();
        } else {
            alert('❌ Failed to create product');
        }
    } catch (error) {
        console.error('Error creating product:', error);
        alert('❌ Error creating product');
    }
}

async function deleteProduct(id) {
    if (!confirm('Delete this product?')) return;
    
    try {
        const response = await fetch(`${API_BASE}/products/${id}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            alert('✅ Product deleted!');
            loadProducts();
        } else {
            alert('❌ Failed to delete product');
        }
    } catch (error) {
        console.error('Error deleting product:', error);
        alert('❌ Error deleting product');
    }
}

// ========== ORDERS ==========

function toggleOrderForm() {
    const form = document.getElementById('order-form');
    if (form.style.display === 'none') {
        loadProductsForOrder();
        form.style.display = 'block';
    } else {
        form.style.display = 'none';
    }
}

async function loadProductsForOrder() {
    try {
        const response = await fetch(`${API_BASE}/products`);
        const products = await response.json();
        const select = document.getElementById('order-product');
        
        select.innerHTML = '<option value="">Select Product</option>' +
            products.map(p => `
                <option value="${p.productId}">${p.name} - $${p.price} (Stock: ${p.availableStock})</option>
            `).join('');
    } catch (error) {
        console.error('Error loading products for order:', error);
    }
}

async function loadOrders() {
    const loading = document.getElementById('orders-loading');
    const empty = document.getElementById('orders-empty');
    const table = document.getElementById('orders-table');
    
    loading.style.display = 'block';
    empty.style.display = 'none';
    table.style.display = 'none';
    
    try {
        const response = await fetch(`${API_BASE}/orders`);
        ordersData = await response.json();
        
        loading.style.display = 'none';
        
        if (ordersData.length === 0) {
            empty.style.display = 'block';
        } else {
            table.style.display = 'table';
            renderOrders();
        }
    } catch (error) {
        console.error('Error loading orders:', error);
        loading.innerHTML = '<p style="color: red;">Failed to load orders. Is the API Gateway running?</p>';
    }
}

function renderOrders() {
    const tbody = document.getElementById('orders-tbody');
    tbody.innerHTML = ordersData.map(order => `
        <tr>
            <td>${order.customerId}</td>
            <td>${order.productName || order.productId.substring(0, 8) + '...'}</td>
            <td>${order.quantity}</td>
            <td>$${order.totalAmount?.toFixed(2) || '0.00'}</td>
            <td>
                <span class="badge badge-${
                    order.status === 'COMPLETED' ? 'success' : 
                    order.status === 'PENDING' ? 'warning' : 'danger'
                }">
                    ${order.status}
                </span>
            </td>
            <td>
                ${order.status === 'PENDING' ? `
                    <button class="btn btn-success btn-sm" onclick="updateOrderStatus('${order.orderId}', 'CONFIRMED')">
                        ✅ Confirm
                    </button>
                    <button class="btn btn-danger btn-sm" onclick="updateOrderStatus('${order.orderId}', 'CANCELLED')">
                        ❌ Cancel
                    </button>
                ` : ''}
                ${order.status === 'CONFIRMED' ? `
                    <button class="btn btn-success btn-sm" onclick="updateOrderStatus('${order.orderId}', 'COMPLETED')">
                        ✔️ Complete
                    </button>
                ` : ''}
            </td>
        </tr>
    `).join('');
}

async function createOrder(event) {
    event.preventDefault();
    
    const data = {
        customerId: document.getElementById('order-customer').value,
        productId: document.getElementById('order-product').value,
        quantity: parseInt(document.getElementById('order-quantity').value)
    };
    
    try {
        const response = await fetch(`${API_BASE}/orders`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            alert('✅ Order created successfully!');
            event.target.reset();
            toggleOrderForm();
            loadOrders();
        } else {
            alert('❌ Failed to create order');
        }
    } catch (error) {
        console.error('Error creating order:', error);
        alert('❌ Error creating order');
    }
}

async function updateOrderStatus(orderId, newStatus) {
    try {
        const response = await fetch(`${API_BASE}/orders/${orderId}/status`, {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ status: newStatus, reason: `Updated to ${newStatus}` })
        });
        
        if (response.ok) {
            alert(`✅ Order status updated to ${newStatus}!`);
            loadOrders();
        } else {
            alert('❌ Failed to update order status');
        }
    } catch (error) {
        console.error('Error updating order status:', error);
        alert('❌ Error updating order status');
    }
}

// ========== PAYMENTS ==========

function togglePaymentForm() {
    const form = document.getElementById('payment-form');
    if (form.style.display === 'none') {
        loadOrdersForPayment();
        form.style.display = 'block';
    } else {
        form.style.display = 'none';
    }
}

async function loadOrdersForPayment() {
    try {
        const response = await fetch(`${API_BASE}/orders`);
        const orders = await response.json();
        const activeOrders = orders.filter(o => o.status !== 'CANCELLED');
        const select = document.getElementById('payment-order');
        
        select.innerHTML = '<option value="">Select Order</option>' +
            activeOrders.map(o => `
                <option value="${o.orderId}" data-customer="${o.customerId}" data-amount="${o.totalAmount}">
                    Order #${o.orderId.substring(0, 8)}... - ${o.customerId} - $${o.totalAmount}
                </option>
            `).join('');
    } catch (error) {
        console.error('Error loading orders for payment:', error);
    }
}

function selectOrder(orderId) {
    const select = document.getElementById('payment-order');
    const option = select.options[select.selectedIndex];
    
    if (option && option.value) {
        document.getElementById('payment-customer').value = option.dataset.customer;
        document.getElementById('payment-amount').value = option.dataset.amount;
    }
}

async function loadPayments() {
    const loading = document.getElementById('payments-loading');
    const empty = document.getElementById('payments-empty');
    const table = document.getElementById('payments-table');
    
    loading.style.display = 'block';
    empty.style.display = 'none';
    table.style.display = 'none';
    
    try {
        const response = await fetch(`${API_BASE}/payments`);
        paymentsData = await response.json();
        
        loading.style.display = 'none';
        
        if (paymentsData.length === 0) {
            empty.style.display = 'block';
        } else {
            table.style.display = 'table';
            renderPayments();
        }
    } catch (error) {
        console.error('Error loading payments:', error);
        loading.innerHTML = '<p style="color: red;">Failed to load payments. Is the API Gateway running?</p>';
    }
}

function renderPayments() {
    const tbody = document.getElementById('payments-tbody');
    tbody.innerHTML = paymentsData.map(payment => `
        <tr>
            <td><code>${payment.paymentId.substring(0, 8)}...</code></td>
            <td><code>${payment.orderId.substring(0, 8)}...</code></td>
            <td>${payment.customerId}</td>
            <td><strong>$${payment.amount?.toFixed(2) || '0.00'}</strong></td>
            <td>${payment.paymentMethod}</td>
            <td>
                <span class="badge badge-${
                    payment.status === 'COMPLETED' ? 'success' : 
                    payment.status === 'PENDING' ? 'warning' : 'danger'
                }">
                    ${payment.status}
                </span>
            </td>
        </tr>
    `).join('');
}

async function createPayment(event) {
    event.preventDefault();
    
    const data = {
        orderId: document.getElementById('payment-order').value,
        customerId: document.getElementById('payment-customer').value,
        amount: parseFloat(document.getElementById('payment-amount').value),
        paymentMethod: document.getElementById('payment-method').value
    };
    
    try {
        const response = await fetch(`${API_BASE}/payments`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            alert('✅ Payment processed successfully!');
            event.target.reset();
            togglePaymentForm();
            loadPayments();
        } else {
            alert('❌ Failed to process payment');
        }
    } catch (error) {
        console.error('Error processing payment:', error);
        alert('❌ Error processing payment');
    }
}
