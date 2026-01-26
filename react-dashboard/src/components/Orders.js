import React, { useState, useEffect } from 'react';

const API_BASE = '/api/cqrs/orders'; // CQRS endpoints

function Orders() {
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    customerId: '',
    productId: '',
    quantity: ''
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [ordersRes, productsRes] = await Promise.all([
        fetch(`${API_BASE}`), // CQRS Query for orders
        fetch(`/api/cqrs/products`) // CQRS Query for products
      ]);
      const ordersData = await ordersRes.json();
      const productsData = await productsRes.json();
      console.log('Orders CQRS Response:', ordersData); // Debug
      console.log('Products CQRS Response:', productsData); // Debug
      setOrders(Array.isArray(ordersData) ? ordersData : []);
      setProducts(Array.isArray(productsData) ? productsData : []);
    } catch (error) {
      console.error('Error loading data:', error);
      alert('Failed to load orders: ' + error.message);
      setOrders([]);
      setProducts([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_BASE}`, { // CQRS Command
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...formData,
          quantity: parseInt(formData.quantity)
        })
      });
      if (!response.ok) throw new Error('Failed to create order');
      setFormData({ customerId: '', productId: '', quantity: '' });
      setShowForm(false);
      // Wait for CQRS eventual consistency
      setTimeout(loadData, 500);
      alert('✅ Order created successfully via CQRS!');
    } catch (error) {
      console.error('Error creating order:', error);
      alert('❌ Failed to create order');
    }
  };

  const handleUpdateStatus = async (orderId, newStatus) => {
    try {
      const response = await fetch(`${API_BASE}/${orderId}/status?status=${newStatus}`, { // CQRS Command
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' }
      });
      if (!response.ok) throw new Error('Failed to update status');
      // Wait for CQRS eventual consistency
      setTimeout(loadData, 500);
      alert(`✅ Order status updated to ${newStatus} via CQRS!`);
    } catch (error) {
      console.error('Error updating status:', error);
      alert('❌ Failed to update status');
    }
  };

  if (loading) return <div className="loading">Loading orders...</div>;

  return (
    <div className="section">
      <div className="section-header">
        <h2>📋 Orders Management</h2>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? '❌ Cancel' : '➕ Create Order'}
        </button>
      </div>

      {showForm && (
        <form className="form-card" onSubmit={handleSubmit}>
          <h3>Create New Order</h3>
          <input
            type="text"
            placeholder="Customer ID (e.g., customer-001)"
            value={formData.customerId}
            onChange={(e) => setFormData({...formData, customerId: e.target.value})}
            required
          />
          <select
            value={formData.productId}
            onChange={(e) => setFormData({...formData, productId: e.target.value})}
            required
          >
            <option value="">Select Product</option>
            {products.map(product => (
              <option key={product.productId} value={product.productId}>
                {product.name} - ${product.price} (Stock: {product.availableStock})
              </option>
            ))}
          </select>
          <input
            type="number"
            placeholder="Quantity"
            value={formData.quantity}
            onChange={(e) => setFormData({...formData, quantity: e.target.value})}
            required
            min="1"
          />
          <button type="submit" className="btn btn-success">Create Order</button>
        </form>
      )}

      <div className="table-container">
        {orders.length === 0 ? (
          <p className="empty-state">No orders found. Create one!</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Customer</th>
                <th>Product</th>
                <th>Quantity</th>
                <th>Total</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {orders.map(order => (
                <tr key={order.orderId}>
                  <td>{order.customerId}</td>
                  <td>{order.productName || order.productId}</td>
                  <td>{order.quantity}</td>
                  <td>${order.totalAmount?.toFixed(2)}</td>
                  <td>
                    <span className={`badge badge-${
                      order.status === 'COMPLETED' ? 'success' : 
                      order.status === 'PENDING' ? 'warning' : 'danger'
                    }`}>
                      {order.status}
                    </span>
                  </td>
                  <td>
                    {order.status === 'PENDING' && (
                      <>
                        <button 
                          className="btn btn-success btn-sm"
                          onClick={() => handleUpdateStatus(order.orderId, 'CONFIRMED')}
                        >
                          ✅ Confirm
                        </button>
                        <button 
                          className="btn btn-danger btn-sm"
                          onClick={() => handleUpdateStatus(order.orderId, 'CANCELLED')}
                        >
                          ❌ Cancel
                        </button>
                      </>
                    )}
                    {order.status === 'CONFIRMED' && (
                      <button 
                        className="btn btn-success btn-sm"
                        onClick={() => handleUpdateStatus(order.orderId, 'COMPLETED')}
                      >
                        ✔️ Complete
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default Orders;
