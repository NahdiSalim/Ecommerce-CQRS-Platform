import React, { useState, useEffect } from 'react';

const API_BASE = '/api/cqrs/payments'; // CQRS endpoints

function Payments() {
  const [payments, setPayments] = useState([]);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    orderId: '',
    customerId: '',
    amount: '',
    paymentMethod: 'CREDIT_CARD'
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [paymentsRes, ordersRes] = await Promise.all([
        fetch(`${API_BASE}`), // CQRS Query for payments
        fetch(`/api/cqrs/orders`) // CQRS Query for orders
      ]);
      const paymentsData = await paymentsRes.json();
      const ordersData = await ordersRes.json();
      console.log('Payments CQRS Response:', paymentsData); // Debug
      console.log('Orders CQRS Response:', ordersData); // Debug
      setPayments(Array.isArray(paymentsData) ? paymentsData : []);
      const ordersArray = Array.isArray(ordersData) ? ordersData : [];
      setOrders(ordersArray.filter(o => o.status !== 'CANCELLED'));
    } catch (error) {
      console.error('Error loading data:', error);
      alert('Failed to load payments: ' + error.message);
      setPayments([]);
      setOrders([]);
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
          amount: parseFloat(formData.amount)
        })
      });
      if (!response.ok) throw new Error('Failed to process payment');
      setFormData({ orderId: '', customerId: '', amount: '', paymentMethod: 'CREDIT_CARD' });
      setShowForm(false);
      // Wait for CQRS eventual consistency
      setTimeout(loadData, 500);
      alert('✅ Payment processed successfully via CQRS!');
    } catch (error) {
      console.error('Error processing payment:', error);
      alert('❌ Failed to process payment');
    }
  };

  const handleOrderSelect = (e) => {
    const orderId = e.target.value;
    const order = orders.find(o => o.orderId === orderId);
    if (order) {
      setFormData({
        ...formData,
        orderId: orderId,
        customerId: order.customerId,
        amount: order.totalAmount?.toString() || ''
      });
    }
  };

  if (loading) return <div className="loading">Loading payments...</div>;

  return (
    <div className="section">
      <div className="section-header">
        <h2>💳 Payments Management</h2>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? '❌ Cancel' : '➕ Process Payment'}
        </button>
      </div>

      {showForm && (
        <form className="form-card" onSubmit={handleSubmit}>
          <h3>Process Payment</h3>
          <select
            value={formData.orderId}
            onChange={handleOrderSelect}
            required
          >
            <option value="">Select Order</option>
            {orders.map(order => (
              <option key={order.orderId} value={order.orderId}>
                Order #{order.orderId.substring(0, 8)}... - {order.customerId} - ${order.totalAmount}
              </option>
            ))}
          </select>
          <input
            type="text"
            placeholder="Customer ID"
            value={formData.customerId}
            onChange={(e) => setFormData({...formData, customerId: e.target.value})}
            required
          />
          <input
            type="number"
            step="0.01"
            placeholder="Amount"
            value={formData.amount}
            onChange={(e) => setFormData({...formData, amount: e.target.value})}
            required
          />
          <select
            value={formData.paymentMethod}
            onChange={(e) => setFormData({...formData, paymentMethod: e.target.value})}
            required
          >
            <option value="CREDIT_CARD">💳 Credit Card</option>
            <option value="DEBIT_CARD">💳 Debit Card</option>
            <option value="PAYPAL">🅿️ PayPal</option>
            <option value="BANK_TRANSFER">🏦 Bank Transfer</option>
          </select>
          <button type="submit" className="btn btn-success">Process Payment</button>
        </form>
      )}

      <div className="table-container">
        {payments.length === 0 ? (
          <p className="empty-state">No payments found. Process one!</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Payment ID</th>
                <th>Order ID</th>
                <th>Customer</th>
                <th>Amount</th>
                <th>Method</th>
                <th>Status</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {payments.map(payment => (
                <tr key={payment.paymentId}>
                  <td><code>{payment.paymentId.substring(0, 8)}...</code></td>
                  <td><code>{payment.orderId.substring(0, 8)}...</code></td>
                  <td>{payment.customerId}</td>
                  <td><strong>${payment.amount?.toFixed(2)}</strong></td>
                  <td>{payment.paymentMethod}</td>
                  <td>
                    <span className={`badge badge-${
                      payment.status === 'COMPLETED' ? 'success' : 
                      payment.status === 'PENDING' ? 'warning' : 'danger'
                    }`}>
                      {payment.status}
                    </span>
                  </td>
                  <td>{new Date(payment.createdAt).toLocaleDateString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default Payments;
