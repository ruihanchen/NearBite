import { useState, useEffect } from 'react';
import api from '../api/axios';
import styles from './OwnerDashboard.module.css';
 
// same transitions as the backend OrderStatus enum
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
  const [loading, setLoading] = useState(true);
  const [selectedStatus, setSelectedStatus] = useState({});
 
  useEffect(() => {
    fetchDashboard();
  }, []);
 
  const fetchDashboard = async () => {
    try {
      const restRes = await api.get('/restaurants/mine');
      setRestaurant(restRes.data);
 
      const ordersRes = await api.get(`/orders/restaurant/${restRes.data.id}`);
      setOrders(ordersRes.data);
    } catch (err) {
      console.error('Failed to load dashboard', err);
    } finally {
      setLoading(false);
    }
  };
 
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
 
      <h2 className={styles.ordersTitle}>Incoming Orders</h2>
 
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
    </div>
  );
}
 
export default OwnerDashboard;