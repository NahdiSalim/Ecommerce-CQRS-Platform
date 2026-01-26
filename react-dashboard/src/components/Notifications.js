import React, { useState, useEffect } from 'react';

const API_BASE = '/api/notifications';

function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filterType, setFilterType] = useState('ALL');
  const [filterRecipient, setFilterRecipient] = useState('');

  useEffect(() => {
    loadNotifications();
    // Auto-refresh every 5 seconds
    const interval = setInterval(loadNotifications, 5000);
    return () => clearInterval(interval);
  }, [filterType, filterRecipient]);

  const loadNotifications = async () => {
    try {
      setLoading(true);
      let url = API_BASE;
      
      if (filterRecipient) {
        url = `${API_BASE}/recipient/${filterRecipient}`;
      } else if (filterType !== 'ALL') {
        url = `${API_BASE}/type/${filterType}`;
      }
      
      const response = await fetch(url);
      const data = await response.json();
      console.log('Notifications Response:', data);
      setNotifications(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error loading notifications:', error);
      setNotifications([]);
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadgeClass = (status) => {
    switch(status) {
      case 'SENT': return 'badge-success';
      case 'FAILED': return 'badge-danger';
      case 'PENDING': return 'badge-warning';
      default: return 'badge-secondary';
    }
  };

  const getTypeIcon = (type) => {
    if (type.includes('ORDER')) return '📋';
    if (type.includes('PAYMENT')) return '💳';
    if (type.includes('PRODUCT')) return '📦';
    return '🔔';
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleString();
  };

  if (loading && notifications.length === 0) {
    return <div className="loading">Loading notifications...</div>;
  }

  return (
    <div className="section">
      <div className="section-header">
        <h2>🔔 Notifications Center</h2>
        <button className="btn btn-primary" onClick={loadNotifications} disabled={loading}>
          {loading ? '🔄 Loading...' : '🔄 Refresh'}
        </button>
      </div>

      <div className="form-card" style={{marginBottom: '20px'}}>
        <div style={{display: 'flex', gap: '15px', flexWrap: 'wrap'}}>
          <div style={{flex: '1', minWidth: '200px'}}>
            <label style={{display: 'block', marginBottom: '5px', fontWeight: 'bold'}}>
              Filter by Type
            </label>
            <select
              value={filterType}
              onChange={(e) => {
                setFilterType(e.target.value);
                setFilterRecipient('');
              }}
              style={{width: '100%', padding: '8px', borderRadius: '4px', border: '1px solid #ddd'}}
            >
              <option value="ALL">All Types</option>
              <option value="ORDER_CREATED">Order Created</option>
              <option value="ORDER_CONFIRMED">Order Confirmed</option>
              <option value="ORDER_COMPLETED">Order Completed</option>
              <option value="PAYMENT_COMPLETED">Payment Completed</option>
              <option value="PAYMENT_FAILED">Payment Failed</option>
              <option value="PRODUCT_CREATED">Product Created</option>
            </select>
          </div>

          <div style={{flex: '1', minWidth: '200px'}}>
            <label style={{display: 'block', marginBottom: '5px', fontWeight: 'bold'}}>
              Filter by Recipient
            </label>
            <input
              type="text"
              placeholder="Enter customer ID or email"
              value={filterRecipient}
              onChange={(e) => {
                setFilterRecipient(e.target.value);
                setFilterType('ALL');
              }}
              style={{width: '100%', padding: '8px', borderRadius: '4px', border: '1px solid #ddd'}}
            />
          </div>

          {(filterType !== 'ALL' || filterRecipient) && (
            <button 
              className="btn btn-secondary"
              onClick={() => {
                setFilterType('ALL');
                setFilterRecipient('');
              }}
              style={{alignSelf: 'flex-end'}}
            >
              Clear Filters
            </button>
          )}
        </div>
      </div>

      <div className="stats-grid" style={{marginBottom: '20px'}}>
        <div className="stat-card">
          <h3>Total Notifications</h3>
          <p className="stat-number">{notifications.length}</p>
        </div>
        <div className="stat-card">
          <h3>Sent Successfully</h3>
          <p className="stat-number" style={{color: '#28a745'}}>
            {notifications.filter(n => n.status === 'SENT').length}
          </p>
        </div>
        <div className="stat-card">
          <h3>Failed</h3>
          <p className="stat-number" style={{color: '#dc3545'}}>
            {notifications.filter(n => n.status === 'FAILED').length}
          </p>
        </div>
        <div className="stat-card">
          <h3>Pending</h3>
          <p className="stat-number" style={{color: '#ffc107'}}>
            {notifications.filter(n => n.status === 'PENDING').length}
          </p>
        </div>
      </div>

      <div className="table-container">
        {notifications.length === 0 ? (
          <p className="empty-state">
            {filterType !== 'ALL' || filterRecipient 
              ? 'No notifications found matching your filters.' 
              : 'No notifications yet. They will appear here when events are triggered!'}
          </p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Type</th>
                <th>Recipient</th>
                <th>Subject</th>
                <th>Message</th>
                <th>Channel</th>
                <th>Status</th>
                <th>Created</th>
                <th>Sent</th>
              </tr>
            </thead>
            <tbody>
              {notifications.map(notification => (
                <tr key={notification.notificationId}>
                  <td>
                    <span style={{fontSize: '1.2em', marginRight: '5px'}}>
                      {getTypeIcon(notification.type)}
                    </span>
                    <small style={{display: 'block', marginTop: '2px', color: '#666'}}>
                      {notification.type}
                    </small>
                  </td>
                  <td>
                    <strong>{notification.recipient}</strong>
                    {notification.relatedEntityType && (
                      <small style={{display: 'block', color: '#666'}}>
                        {notification.relatedEntityType}: {notification.relatedEntityId?.substring(0, 8)}...
                      </small>
                    )}
                  </td>
                  <td><strong>{notification.subject}</strong></td>
                  <td style={{maxWidth: '300px'}}>
                    <div style={{
                      overflow: 'hidden',
                      textOverflow: 'ellipsis',
                      whiteSpace: 'nowrap'
                    }}>
                      {notification.message}
                    </div>
                  </td>
                  <td>
                    <span className="badge badge-info">
                      {notification.channel}
                    </span>
                  </td>
                  <td>
                    <span className={`badge ${getStatusBadgeClass(notification.status)}`}>
                      {notification.status}
                    </span>
                    {notification.status === 'FAILED' && notification.errorMessage && (
                      <small style={{display: 'block', color: '#dc3545', marginTop: '2px'}}>
                        {notification.errorMessage}
                      </small>
                    )}
                  </td>
                  <td><small>{formatDate(notification.createdAt)}</small></td>
                  <td><small>{formatDate(notification.sentAt)}</small></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default Notifications;
