import { useState, useEffect } from 'react';
import api from '../api/client';
import styles from './OwnerDashboard.module.css';
 
const PLATFORM_FEE_RATE = 0.15;
 
const TRANSITIONS = {
  PLACED: ['CONFIRMED', 'CANCELLED'],
  CONFIRMED: ['PREPARING', 'CANCELLED'],
  PREPARING: ['READY_FOR_PICKUP'],
  READY_FOR_PICKUP: ['OUT_FOR_DELIVERY'],
  OUT_FOR_DELIVERY: ['DELIVERED'],
  DELIVERED: [],
  CANCELLED: [],
};
 
const STATUS_COLORS = {
  PLACED: '#95a5a6',
  CONFIRMED: '#3498db',
  PREPARING: '#f39c12',
  READY_FOR_PICKUP: '#e67e22',
  OUT_FOR_DELIVERY: '#9b59b6',
  DELIVERED: '#27ae60',
  CANCELLED: '#e74c3c',
};
 
function OwnerDashboard() {
  const [restaurant, setRestaurant] = useState(null);
  const [orders, setOrders] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('orders');
  const [selectedStatus, setSelectedStatus] = useState({});
 
  // menu form state
  const [showMenuForm, setShowMenuForm] = useState(false);
  const [editingItem, setEditingItem] = useState(null);
  const [menuForm, setMenuForm] = useState({ name: '', description: '', price: '', available: true });
 
  useEffect(() => {
    fetchDashboard();
  }, []);
 
  const fetchDashboard = async () => {
    try {
      const restRes = await api.get('/restaurants/mine');
      setRestaurant(restRes.data);
 
      const [ordersRes, menuRes] = await Promise.all([
        api.get(`/orders/restaurant/${restRes.data.id}`),
        api.get(`/menu/restaurant/${restRes.data.id}`)
      ]);
      setOrders(ordersRes.data);
      setMenuItems(menuRes.data);
    } catch (err) {
      console.error('Failed to load dashboard', err);
    } finally {
      setLoading(false);
    }
  };
 
  // earnings computed from delivered orders
  const deliveredOrders = orders.filter(o => o.status === 'DELIVERED');
  const grossRevenue = deliveredOrders.reduce((sum, o) => sum + o.totalAmount, 0);
  const platformFee = grossRevenue * PLATFORM_FEE_RATE;
  const netEarnings = grossRevenue - platformFee;
 
  const handleUpdateStatus = async (orderId) => {
    const newStatus = selectedStatus[orderId];
    if (!newStatus) return;
 
    try {
      await api.put(`/orders/${orderId}/status?status=${newStatus}`);
      setOrders(prev => prev.map(order =>
        order.id === orderId ? { ...order, status: newStatus } : order
      ));
      setSelectedStatus(prev => ({ ...prev, [orderId]: '' }));
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update status');
    }
  };
 
  // menu CRUD
  const resetMenuForm = () => {
    setMenuForm({ name: '', description: '', price: '', available: true });
    setEditingItem(null);
    setShowMenuForm(false);
  };
 
  const handleEditClick = (item) => {
    setEditingItem(item);
    setMenuForm({
      name: item.name,
      description: item.description || '',
      price: item.price.toString(),
      available: item.available
    });
    setShowMenuForm(true);
  };
 
  const handleMenuSubmit = async (e) => {
    e.preventDefault();
 
    const payload = {
      name: menuForm.name,
      description: menuForm.description,
      price: parseFloat(menuForm.price),
      available: menuForm.available,
      restaurantId: restaurant.id
    };
 
    try {
      if (editingItem) {
        const res = await api.put(`/menu/${editingItem.id}`, payload);
        setMenuItems(prev => prev.map(item =>
          item.id === editingItem.id ? res.data : item
        ));
      } else {
        const res = await api.post('/menu', payload);
        setMenuItems(prev => [...prev, res.data]);
      }
      resetMenuForm();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to save menu item');
    }
  };
 
  const handleDeleteItem = async (itemId) => {
    if (!window.confirm('Delete this menu item?')) return;
 
    try {
      await api.delete(`/menu/${itemId}`);
      setMenuItems(prev => prev.filter(item => item.id !== itemId));
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete');
    }
  };
 
  const handleToggleAvailable = async (item) => {
    const payload = {
      name: item.name,
      description: item.description,
      price: item.price,
      available: !item.available,
      restaurantId: restaurant.id
    };
 
    try {
      const res = await api.put(`/menu/${item.id}`, payload);
      setMenuItems(prev => prev.map(m => m.id === item.id ? res.data : m));
    } catch (err) {
      alert('Failed to update availability');
    }
  };
 
  if (loading) return <div className={styles.loading}>Loading...</div>;
 
  if (!restaurant) {
    return (
      <div className={styles.loading}>
        <h2>No restaurant found</h2>
        <p>Create a restaurant first to see your dashboard.</p>
      </div>
    );
  }
 
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>{restaurant.name}</h1>
        {restaurant.cuisineType && (
          <span className={styles.cuisine}>{restaurant.cuisineType}</span>
        )}
      </div>
 
      <div className={styles.earningsCard}>
        <div className={styles.earningsRow}>
          <div className={styles.earningStat}>
            <span className={styles.earningLabel}>Completed Orders</span>
            <span className={styles.earningValue}>{deliveredOrders.length}</span>
          </div>
          <div className={styles.earningStat}>
            <span className={styles.earningLabel}>Gross Revenue</span>
            <span className={styles.earningValue}>${grossRevenue.toFixed(2)}</span>
          </div>
          <div className={styles.earningStat}>
            <span className={styles.earningLabel}>Platform Fee (15%)</span>
            <span className={styles.earningValueFee}>-${platformFee.toFixed(2)}</span>
          </div>
          <div className={styles.earningStat}>
            <span className={styles.earningLabel}>Net Earnings</span>
            <span className={styles.earningValueNet}>${netEarnings.toFixed(2)}</span>
          </div>
        </div>
      </div>
 
      <div className={styles.tabs}>
        <button
          className={`${styles.tab} ${activeTab === 'orders' ? styles.tabActive : ''}`}
          onClick={() => setActiveTab('orders')}
        >
          Orders ({orders.length})
        </button>
        <button
          className={`${styles.tab} ${activeTab === 'menu' ? styles.tabActive : ''}`}
          onClick={() => setActiveTab('menu')}
        >
          Menu ({menuItems.length})
        </button>
      </div>
 
      {activeTab === 'orders' && (
        <>
          {orders.length === 0 ? (
            <p className={styles.empty}>No orders yet</p>
          ) : (
            <div className={styles.orderList}>
              {orders.map(order => {
                const nextStatuses = TRANSITIONS[order.status] || [];
 
                return (
                  <div key={order.id} className={styles.orderCard}>
                    <div className={styles.orderHeader}>
                      <div>
                        <h3>Order #{order.id}</h3>
                        <span className={styles.orderTime}>
                          {new Date(order.orderTime).toLocaleString()}
                        </span>
                      </div>
                      <span
                        className={styles.status}
                        style={{ background: STATUS_COLORS[order.status] || '#95a5a6' }}
                      >
                        {order.status.replace(/_/g, ' ')}
                      </span>
                    </div>
 
                    <div className={styles.items}>
                      {order.items.map((item, i) => (
                        <div key={i} className={styles.orderItem}>
                          <span>{item.name} × {item.quantity}</span>
                          <span>${(item.price * item.quantity).toFixed(2)}</span>
                        </div>
                      ))}
                    </div>
 
                    <div className={styles.orderFooter}>
                      <div>
                        <span className={styles.address}>Deliver to: {order.deliveryAddress}</span>
                        <span className={styles.total}>${order.totalAmount.toFixed(2)}</span>
                      </div>
 
                      {nextStatuses.length > 0 && (
                        <div className={styles.statusControls}>
                          <select
                            value={selectedStatus[order.id] || ''}
                            onChange={(e) => setSelectedStatus(prev => ({
                              ...prev, [order.id]: e.target.value
                            }))}
                            className={styles.statusSelect}
                          >
                            <option value="">Change status...</option>
                            {nextStatuses.map(s => (
                              <option key={s} value={s}>
                                {s.replace(/_/g, ' ')}
                              </option>
                            ))}
                          </select>
                          <button
                            className={styles.updateBtn}
                            onClick={() => handleUpdateStatus(order.id)}
                            disabled={!selectedStatus[order.id]}
                          >
                            Update
                          </button>
                        </div>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}
 
      {activeTab === 'menu' && (
        <>
          <button
            className={styles.addItemBtn}
            onClick={() => { resetMenuForm(); setShowMenuForm(true); }}
          >
            + Add Menu Item
          </button>
 
          {showMenuForm && (
            <form onSubmit={handleMenuSubmit} className={styles.menuForm}>
              <h3>{editingItem ? 'Edit Item' : 'New Item'}</h3>
              <input
                type="text"
                placeholder="Item name"
                value={menuForm.name}
                onChange={(e) => setMenuForm(prev => ({ ...prev, name: e.target.value }))}
                className={styles.formInput}
                required
              />
              <input
                type="text"
                placeholder="Description (optional)"
                value={menuForm.description}
                onChange={(e) => setMenuForm(prev => ({ ...prev, description: e.target.value }))}
                className={styles.formInput}
              />
              <input
                type="number"
                step="0.01"
                placeholder="Price"
                value={menuForm.price}
                onChange={(e) => setMenuForm(prev => ({ ...prev, price: e.target.value }))}
                className={styles.formInput}
                required
              />
              <div className={styles.formActions}>
                <button type="submit" className={styles.saveBtn}>
                  {editingItem ? 'Save Changes' : 'Add Item'}
                </button>
                <button type="button" className={styles.cancelBtn} onClick={resetMenuForm}>
                  Cancel
                </button>
              </div>
            </form>
          )}
 
          <div className={styles.menuList}>
            {menuItems.map(item => (
              <div key={item.id} className={`${styles.menuCard} ${!item.available ? styles.unavailable : ''}`}>
                <div className={styles.menuInfo}>
                  <h3>{item.name}</h3>
                  {item.description && <p>{item.description}</p>}
                  <span className={styles.price}>${item.price.toFixed(2)}</span>
                </div>
                <div className={styles.menuActions}>
                  <button
                    className={`${styles.availToggle} ${item.available ? styles.toggleOn : styles.toggleOff}`}
                    onClick={() => handleToggleAvailable(item)}
                  >
                    {item.available ? 'Available' : 'Unavailable'}
                  </button>
                  <button className={styles.editBtn} onClick={() => handleEditClick(item)}>
                    Edit
                  </button>
                  <button className={styles.deleteBtn} onClick={() => handleDeleteItem(item.id)}>
                    Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}
 
export default OwnerDashboard;