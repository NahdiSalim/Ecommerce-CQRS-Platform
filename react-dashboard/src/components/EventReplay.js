import React, { useState, useEffect } from 'react';

const API_BASE = '/api/events';

function EventReplay() {
  const [events, setEvents] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [selectedEvent, setSelectedEvent] = useState(null);
  const [filterType, setFilterType] = useState('ALL');
  const [viewMode, setViewMode] = useState('recent'); // recent, all, stats

  useEffect(() => {
    loadData();
    // Auto-refresh every 10 seconds
    const interval = setInterval(loadData, 10000);
    return () => clearInterval(interval);
  }, [viewMode, filterType]);

  const loadData = async () => {
    try {
      setLoading(true);
      
      if (viewMode === 'stats') {
        const statsRes = await fetch(`${API_BASE}/store/stats`);
        const statsData = await statsRes.json();
        setStats(statsData);
      } else {
        let url = `${API_BASE}/store/recent?limit=50`;
        
        if (viewMode === 'all') {
          url = `${API_BASE}/store?offset=0&limit=100`;
        }
        
        if (filterType !== 'ALL') {
          url = `${API_BASE}/store/type/${filterType}?limit=50`;
        }
        
        const response = await fetch(url);
        const data = await response.json();
        setEvents(Array.isArray(data) ? data : []);
      }
    } catch (error) {
      console.error('Error loading events:', error);
    } finally {
      setLoading(false);
    }
  };

  const formatPayload = (payload) => {
    if (!payload) return 'N/A';
    try {
      // Try to parse and pretty print JSON
      const parsed = JSON.parse(payload);
      return JSON.stringify(parsed, null, 2);
    } catch {
      return payload;
    }
  };

  const formatTimestamp = (timestamp) => {
    if (!timestamp) return 'N/A';
    return new Date(timestamp).toLocaleString();
  };

  const getEventTypeColor = (type) => {
    if (type && type.includes('Created')) return '#28a745';
    if (type && type.includes('Updated')) return '#ffc107';
    if (type && type.includes('Failed')) return '#dc3545';
    if (type && type.includes('Validated')) return '#17a2b8';
    return '#6c757d';
  };

  const extractEventName = (payloadType) => {
    if (!payloadType) return 'Unknown';
    const parts = payloadType.split('.');
    return parts[parts.length - 1];
  };

  if (loading && events.length === 0 && !stats) {
    return <div className="loading">Loading event store...</div>;
  }

  return (
    <div className="section">
      <div className="section-header">
        <h2>🔄 Event Replay Dashboard</h2>
        <div style={{display: 'flex', gap: '10px'}}>
          <button 
            className={`btn ${viewMode === 'recent' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setViewMode('recent')}
          >
            📅 Recent Events
          </button>
          <button 
            className={`btn ${viewMode === 'all' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setViewMode('all')}
          >
            📋 All Events
          </button>
          <button 
            className={`btn ${viewMode === 'stats' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setViewMode('stats')}
          >
            📊 Statistics
          </button>
          <button className="btn btn-success" onClick={loadData} disabled={loading}>
            {loading ? '🔄 Loading...' : '🔄 Refresh'}
          </button>
        </div>
      </div>

      {viewMode === 'stats' && stats && (
        <div>
          <div className="stats-grid" style={{marginBottom: '20px'}}>
            <div className="stat-card">
              <h3>Total Events</h3>
              <p className="stat-number" style={{color: '#007bff'}}>{stats.totalEvents}</p>
            </div>
            <div className="stat-card">
              <h3>Total Aggregates</h3>
              <p className="stat-number" style={{color: '#28a745'}}>{stats.totalAggregates}</p>
            </div>
            <div className="stat-card">
              <h3>Event Types</h3>
              <p className="stat-number" style={{color: '#ffc107'}}>{stats.eventsByType?.length || 0}</p>
            </div>
          </div>

          <div className="form-card">
            <h3>📊 Events by Type</h3>
            <table>
              <thead>
                <tr>
                  <th>Event Type</th>
                  <th>Count</th>
                </tr>
              </thead>
              <tbody>
                {stats.eventsByType?.map((item, idx) => (
                  <tr key={idx}>
                    <td><strong>{extractEventName(item.payload_type)}</strong></td>
                    <td><span className="badge badge-info">{item.count}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {viewMode !== 'stats' && (
        <>
          <div className="form-card" style={{marginBottom: '20px'}}>
            <label style={{display: 'block', marginBottom: '5px', fontWeight: 'bold'}}>
              Filter by Event Type
            </label>
            <select
              value={filterType}
              onChange={(e) => setFilterType(e.target.value)}
              style={{width: '100%', padding: '8px', borderRadius: '4px', border: '1px solid #ddd'}}
            >
              <option value="ALL">All Events</option>
              <option value="ProductCreatedEvent">Product Created</option>
              <option value="StockReservedEvent">Stock Reserved</option>
              <option value="OrderCreatedEvent">Order Created</option>
              <option value="OrderStatusUpdatedEvent">Order Status Updated</option>
              <option value="PaymentValidatedEvent">Payment Validated</option>
              <option value="PaymentFailedEvent">Payment Failed</option>
            </select>
          </div>

          <div className="table-container">
            {events.length === 0 ? (
              <p className="empty-state">No events found in the event store.</p>
            ) : (
              <table>
                <thead>
                  <tr>
                    <th>Index</th>
                    <th>Event Type</th>
                    <th>Aggregate ID</th>
                    <th>Sequence</th>
                    <th>Timestamp</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {events.map((event, idx) => (
                    <tr key={event.event_identifier || idx}>
                      <td>
                        <span className="badge badge-secondary">
                          #{event.global_index}
                        </span>
                      </td>
                      <td>
                        <span 
                          className="badge" 
                          style={{
                            backgroundColor: getEventTypeColor(event.payload_type),
                            color: 'white',
                            padding: '5px 10px'
                          }}
                        >
                          {extractEventName(event.payload_type)}
                        </span>
                      </td>
                      <td>
                        <code style={{fontSize: '0.85em'}}>
                          {event.aggregate_identifier?.substring(0, 12)}...
                        </code>
                      </td>
                      <td>
                        <span className="badge badge-info">
                          #{event.sequence_number}
                        </span>
                      </td>
                      <td>
                        <small>{formatTimestamp(event.time_stamp)}</small>
                      </td>
                      <td>
                        <button 
                          className="btn btn-primary btn-sm"
                          onClick={() => setSelectedEvent(event)}
                        >
                          👁️ View Details
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </>
      )}

      {selectedEvent && (
        <div 
          style={{
            position: 'fixed',
            top: '0',
            left: '0',
            right: '0',
            bottom: '0',
            backgroundColor: 'rgba(0,0,0,0.7)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 1000
          }}
          onClick={() => setSelectedEvent(null)}
        >
          <div 
            style={{
              backgroundColor: 'white',
              padding: '30px',
              borderRadius: '10px',
              maxWidth: '800px',
              maxHeight: '80vh',
              overflow: 'auto',
              boxShadow: '0 4px 20px rgba(0,0,0,0.3)'
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <h2 style={{marginTop: 0, borderBottom: '2px solid #007bff', paddingBottom: '10px'}}>
              Event Details - #{selectedEvent.global_index}
            </h2>
            
            <div style={{marginBottom: '15px'}}>
              <strong>Event Type:</strong>
              <div style={{
                backgroundColor: getEventTypeColor(selectedEvent.payload_type),
                color: 'white',
                padding: '10px',
                borderRadius: '5px',
                marginTop: '5px',
                fontSize: '1.1em'
              }}>
                {extractEventName(selectedEvent.payload_type)}
              </div>
            </div>

            <div style={{marginBottom: '15px'}}>
              <strong>Aggregate ID:</strong>
              <div style={{
                backgroundColor: '#f8f9fa',
                padding: '10px',
                borderRadius: '5px',
                marginTop: '5px',
                fontFamily: 'monospace'
              }}>
                {selectedEvent.aggregate_identifier}
              </div>
            </div>

            <div style={{display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '15px', marginBottom: '15px'}}>
              <div>
                <strong>Sequence Number:</strong>
                <div style={{marginTop: '5px'}}>
                  <span className="badge badge-info" style={{fontSize: '1.1em'}}>
                    #{selectedEvent.sequence_number}
                  </span>
                </div>
              </div>
              <div>
                <strong>Timestamp:</strong>
                <div style={{marginTop: '5px', fontSize: '0.9em'}}>
                  {formatTimestamp(selectedEvent.time_stamp)}
                </div>
              </div>
            </div>

            <div style={{marginBottom: '15px'}}>
              <strong>Event Identifier:</strong>
              <div style={{
                backgroundColor: '#f8f9fa',
                padding: '5px',
                borderRadius: '5px',
                marginTop: '5px',
                fontSize: '0.85em',
                fontFamily: 'monospace'
              }}>
                {selectedEvent.event_identifier}
              </div>
            </div>

            <div style={{marginBottom: '20px'}}>
              <strong>Payload (Event Data):</strong>
              <pre style={{
                backgroundColor: '#282c34',
                color: '#61dafb',
                padding: '15px',
                borderRadius: '5px',
                marginTop: '5px',
                overflow: 'auto',
                maxHeight: '300px',
                fontSize: '0.85em'
              }}>
                {formatPayload(selectedEvent.payload)}
              </pre>
            </div>

            <button 
              className="btn btn-danger"
              onClick={() => setSelectedEvent(null)}
              style={{width: '100%'}}
            >
              ✖️ Close
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default EventReplay;
