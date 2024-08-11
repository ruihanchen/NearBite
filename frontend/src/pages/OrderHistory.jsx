import { useState, useEffect, useRef } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../api/client';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import styles from './OrderHistory.module.css';
 
const STATUS_COLORS = {
  PLACED: '#95a5a6',
  CONFIRMED: '#3498db',
  PREPARING: '#f39c12',
  READY_FOR_PICKUP: '#e67e22',
  OUT_FOR_DELIVERY: '#9b59b6',
  DELIVERED: '#27ae60',
  CANCELLED: '#e74c3c',
};
 
function OrderHistory() {
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const clientRef = useRef(null);
 
  useEffect(() => {
    fetchOrders();
  }, []);
 
  // websocket for live status updates
  useEffect(() => {
    if (!user) return;
 
    const client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
      onConnect: () => {
        client.subscribe(`/topic/orders/${user.id}`, (message) => {
          const update = JSON.parse(message.body);
          setOrders(prev => prev.map(order =>
            order.id === update.orderId
              ? { ...order, status: update.newStatus }
              : order
          ));
        });
      },
      // don't spam the console
      debug: () => {},
    });
 
    client.activate();
    clientRef.current = client;
 
    return () => {
      if (clientRef.current) {
        clientRef.current.deactivate();
      }
    };
  }, [user]);
 
  const fetchOrders = async () => {
    try {
      const res = await api.get('/orders');
      setOrders(res.data);
    } catch (err) {
      console.error('Failed to fetch orders', err);
    } finally {
      setLoading(false);
    }
  };
 
  const handleCancel = async (orderId) => {
    if (!window.confirm('Cancel this order?')) return;
 
    try {
      await api.put(`/orders/${orderId}/cancel`);
      setOrders(prev => prev.map(order =>
        order.id === orderId ? { ...order, status: 'CANCELLED' } : order
      ));
    } catch (err) {
      alert(err.response?.data?.message || 'Cannot cancel this order');
    }
  };
 
  if (loading) return <div className={styles.loading}>Loading...</div>;
 
  return (
    <div className={styles.container}>
      <h2>My Orders</h2>
 
      {orders.length === 0 ? (
        <p className={styles.empty}>No orders yet</p>
      ) : (
        <div className={styles.orderList}>
          {orders.map(order => (
            <div key={order.id} className={styles.orderCard}>
              <div className={styles.orderHeader}>
                <div>
                  <h3>Order #{order.id} · {order.restaurantName}</h3>
                  <span className={styles.orderTime}>
                    {new Date(order.orderTime).toLocaleString()}
                  </span>
                </div>
                <div className={styles.headerRight}>
                  <span
                    className={styles.status}
                    style={{ background: STATUS_COLORS[order.status] || '#95a5a6' }}
                  >
                    {order.status.replace(/_/g, ' ')}
                  </span>
                  {(order.status === 'PLACED' || order.status === 'CONFIRMED') && (
                    <button
                      className={styles.cancelBtn}
                      onClick={() => handleCancel(order.id)}
                    >
                      Cancel
                    </button>
                  )}
                </div>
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
                <span>Delivery: {order.deliveryAddress}</span>
                <span className={styles.total}>Total: ${order.totalAmount.toFixed(2)}</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
 
export default OrderHistory;