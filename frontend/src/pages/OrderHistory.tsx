import { useState, useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import client from '../api/client'
import type { OrderResponse, OrderStatusUpdate, PageResponse } from '../api/types'
import { STATUS_COLORS } from '../constants/order'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'
import styles from './OrderHistory.module.css'
import Spinner from '../components/Spinner'
 
const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws'
const PAGE_SIZE = 10
 
export default function OrderHistory() {
  const { user } = useAuth()
  const [orders, setOrders] = useState<OrderResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [hasMore, setHasMore] = useState(false)
  const [page, setPage] = useState(0)
  const clientRef = useRef<Client | null>(null)
 
  useEffect(() => {
    fetchOrders(0)
  }, [])
 
  useEffect(() => {
    if (!user) return
 
    const token = localStorage.getItem('token')
    const stompClient = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      onConnect: () => {
        stompClient.subscribe(`/topic/orders/${user.id}`, async (message) => {
          const update: OrderStatusUpdate = JSON.parse(message.body)
          // fetch updated order to get fresh validTransitions
          try {
            const res = await client.get<OrderResponse>(`/orders/${update.orderId}`)
            setOrders((prev) =>
              prev.map((order) => (order.id === update.orderId ? res.data : order)),
            )
          } catch {
            // fallback: optimistic status update without validTransitions refresh
            setOrders((prev) =>
              prev.map((order) =>
                order.id === update.orderId
                  ? { ...order, status: update.newStatus }
                  : order,
              ),
            )
          }
        })
      },
      debug: () => {},
    })
 
    stompClient.activate()
    clientRef.current = stompClient
 
    return () => {
      clientRef.current?.deactivate()
    }
  }, [user])
 
  const fetchOrders = async (pageNum: number) => {
    try {
      const res = await client.get<PageResponse<OrderResponse>>('/orders', {
        params: { page: pageNum, size: PAGE_SIZE },
      })
      if (pageNum === 0) {
        setOrders(res.data.content)
      } else {
        setOrders((prev) => [...prev, ...res.data.content])
      }
      setHasMore(!res.data.last)
      setPage(pageNum)
    } catch (err) {
      console.error('Failed to fetch orders', err)
    } finally {
      setLoading(false)
    }
  }
 
  const handleCancel = async (orderId: number) => {
    if (!window.confirm('Cancel this order?')) return
 
    try {
      const res = await client.put<OrderResponse>(`/orders/${orderId}/cancel`)
      setOrders((prev) =>
        prev.map((order) => (order.id === orderId ? res.data : order)),
      )
    } catch (err: any) {
      alert(err.response?.data?.message || 'Cannot cancel this order')
    }
  }
 
  if (loading) return <Spinner />
 
  return (
    <div className={styles.container}>
      <h2>My Orders</h2>
 
      {orders.length === 0 ? (
        <div className={styles.empty}>
          <div className={styles.emptyIcon}>📋</div>
          <p>No orders yet</p>
          <Link to="/" className={styles.browseBtn}>Order Something</Link>
        </div>
      ) : (
        <>
          <div className={styles.orderList}>
            {orders.map((order) => (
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
                    {order.validTransitions?.includes('CANCELLED') && (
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
 
          {hasMore && (
            <button className={styles.loadMoreBtn} onClick={() => fetchOrders(page + 1)}>
              Load More
            </button>
          )}
        </>
      )}
    </div>
  )
}