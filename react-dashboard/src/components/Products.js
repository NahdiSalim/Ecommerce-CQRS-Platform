import React, { useState, useEffect } from 'react';

const API_BASE = '/api/cqrs/products'; // CQRS endpoints

function Products() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    availableStock: ''
  });

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    try {
      setLoading(true);
      const response = await fetch(`${API_BASE}`); // CQRS Query (API_BASE already includes /cqrs/products)
      const data = await response.json();
      console.log('Products CQRS Response:', data); // Debug
      // Handle array or single object response
      setProducts(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error loading products:', error);
      alert('Failed to load products: ' + error.message);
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
          price: parseFloat(formData.price),
          availableStock: parseInt(formData.availableStock)
        })
      });
      if (!response.ok) throw new Error('Failed to create product');
      setFormData({ name: '', description: '', price: '', availableStock: '' });
      setShowForm(false);
      // Wait a bit for CQRS eventual consistency
      setTimeout(loadProducts, 500);
      alert('✅ Product created successfully via CQRS!');
    } catch (error) {
      console.error('Error creating product:', error);
      alert('❌ Failed to create product');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this product?')) return;
    try {
      // CQRS Delete Command
      const response = await fetch(`${API_BASE}/${id}`, { method: 'DELETE' });
      if (!response.ok) throw new Error('Failed to delete product');
      setTimeout(loadProducts, 500);
      alert('✅ Product deleted via CQRS! Check Event Replay for ProductDeletedEvent!');
    } catch (error) {
      console.error('Error deleting product:', error);
      alert('❌ Failed to delete product: ' + error.message);
    }
  };

  if (loading) return <div className="loading">Loading products...</div>;

  return (
    <div className="section">
      <div className="section-header">
        <h2>📦 Products Management</h2>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? '❌ Cancel' : '➕ Add Product'}
        </button>
      </div>

      {showForm && (
        <form className="form-card" onSubmit={handleSubmit}>
          <h3>Create New Product</h3>
          <input
            type="text"
            placeholder="Product Name"
            value={formData.name}
            onChange={(e) => setFormData({...formData, name: e.target.value})}
            required
          />
          <textarea
            placeholder="Description"
            value={formData.description}
            onChange={(e) => setFormData({...formData, description: e.target.value})}
            required
          />
          <input
            type="number"
            step="0.01"
            placeholder="Price"
            value={formData.price}
            onChange={(e) => setFormData({...formData, price: e.target.value})}
            required
          />
          <input
            type="number"
            placeholder="Available Stock"
            value={formData.availableStock}
            onChange={(e) => setFormData({...formData, availableStock: e.target.value})}
            required
          />
          <button type="submit" className="btn btn-success">Create Product</button>
        </form>
      )}

      <div className="table-container">
        {products.length === 0 ? (
          <p className="empty-state">No products found. Create one!</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Description</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {products.map(product => (
                <tr key={product.productId}>
                  <td><strong>{product.name}</strong></td>
                  <td>{product.description}</td>
                  <td>${product.price?.toFixed(2)}</td>
                  <td>
                    <span className={`badge ${product.availableStock > 10 ? 'badge-success' : 'badge-warning'}`}>
                      {product.availableStock || 0} units
                    </span>
                  </td>
                  <td>
                    <button 
                      className="btn btn-danger btn-sm"
                      onClick={() => handleDelete(product.productId)}
                    >
                      🗑️ Delete
                    </button>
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

export default Products;
