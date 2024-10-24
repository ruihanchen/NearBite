import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../api/client'
import { useUserOrders, useCancelOrder } from '../hooks/queries'
import { STATUS_COLORS } from '../constants/order'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'
import styles from './OrderHistory.module.css'
import Spinner from '../components/Spinner'

const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws'

export default function OrderHistory() {
    const { user } = useAuth()
    const queryClient = useQueryClient()
    const { data, isLoading, fetchNextPage, hasNextPage, isFetchingNextPage } = useUserOrders()
    const cancelOrder = useCancelOrder()
    const clientRef = useRef<Client | null>(null)

    const orders = data?.pages.flatMap(page => page.content) ?? []

    useEffect(() => {
        if (!user) return

        const token = localStorage.getItem('token')
        const stompClient = new Client({
            webSocketFactory: () => new SockJS(WS_URL),
            connectHeaders: {
                Authorization: `Bearer ${token}`,
            },
            onConnect: () => {
                stompClient.subscribe(`/topic/orders/${user.id}`, () => {
                    // WS confirms a status change happened, refetch to get the latest server state.
                    // invalidateQueries refetches all loaded pages, keeping cache consistent.
                    queryClient.invalidateQueries({ queryKey: ['orders', 'user'] })
                })
            },
            debug: () => {},
        })

        stompClient.activate()
        clientRef.current = stompClient

        return () => {
            clientRef.current?.deactivate()
        }
    }, [user, queryClient])

    const handleCancel = (orderId: number) => {
        if (!window.confirm('Cancel this order?')) return

        cancelOrder.mutate(orderId, {
            onError: (err) => toast.error(getErrorMessage(err)),
        })
    }

    if (isLoading) return <Spinner />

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
                                                disabled={cancelOrder.isPending}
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

                    {hasNextPage && (
                        <button
                            className={styles.loadMoreBtn}
                            onClick={() => fetchNextPage()}
                            disabled={isFetchingNextPage}
                        >
                            {isFetchingNextPage ? 'Loading...' : 'Load More'}
                        </button>
                    )}
                </>
            )}
        </div>
    )
}