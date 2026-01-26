import React, { useState } from 'react';
import Products from './components/Products';
import Orders from './components/Orders';
import Payments from './components/Payments';
import Notifications from './components/Notifications';
import EventReplay from './components/EventReplay';
import './App.css';

function App() {
  const [activeTab, setActiveTab] = useState('products');

  return (
    <div className="app">
      <header className="app-header">
        <h1>🛍️ E-Commerce CQRS Platform</h1>
        <p className="subtitle">Microservices Dashboard via API Gateway</p>
      </header>

      <nav className="tab-nav">
        <button 
          className={`tab-btn ${activeTab === 'products' ? 'active' : ''}`}
          onClick={() => setActiveTab('products')}
        >
          📦 Products
        </button>
        <button 
          className={`tab-btn ${activeTab === 'orders' ? 'active' : ''}`}
          onClick={() => setActiveTab('orders')}
        >
          📋 Orders
        </button>
        <button 
          className={`tab-btn ${activeTab === 'payments' ? 'active' : ''}`}
          onClick={() => setActiveTab('payments')}
        >
          💳 Payments
        </button>
        <button 
          className={`tab-btn ${activeTab === 'notifications' ? 'active' : ''}`}
          onClick={() => setActiveTab('notifications')}
        >
          🔔 Notifications
        </button>
        <button 
          className={`tab-btn ${activeTab === 'events' ? 'active' : ''}`}
          onClick={() => setActiveTab('events')}
        >
          🔄 Event Replay
        </button>
      </nav>

      <main className="app-content">
        {activeTab === 'products' && <Products />}
        {activeTab === 'orders' && <Orders />}
        {activeTab === 'payments' && <Payments />}
        {activeTab === 'notifications' && <Notifications />}
        {activeTab === 'events' && <EventReplay />}
      </main>

      <footer className="app-footer">
        <p>✅ Connected to API Gateway: <code>http://localhost:8080</code></p>
        <p>🎯 Using <strong>CQRS + Event Sourcing</strong> with Axon Framework</p>
        <p>Architecture: React → API Gateway → CQRS Services → Axon Server → Event Store</p>
      </footer>
    </div>
  );
}

export default App;
