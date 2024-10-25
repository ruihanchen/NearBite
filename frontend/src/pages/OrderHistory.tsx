import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../api/client'
import { useUserOrders, useCancelOrder } from '../hooks/queries'
import { STATUS_BADGE } from '../constants/order'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'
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
        <div className="max-w-2xl mx-auto p-6">
            <h2 className="text-xl font-semibold text-stone-800 mb-6">My Orders</h2>

            {orders.length === 0 ? (
                <div className="text-center py-12">
                    <div className="text-5xl mb-3">📋</div>
                    <p className="text-stone-400 mb-6">No orders yet</p>
                    <Link to="/" className="inline-block px-6 py-2.5 bg-orange-600 text-white rounded font-semibold no-underline hover:bg-orange-700 transition-colors">
                        Order Something
                    </Link>
                </div>
            ) : (
                <>
                    <div className="flex flex-col gap-4">
                        {orders.map((order) => (
                            <div key={order.id} className="bg-white rounded-lg shadow-card p-5">
                                <div className="flex justify-between items-start mb-3">
                                    <div>
                                        <h3 className="font-semibold text-stone-800">Order #{order.id} &middot; {order.restaurantName}</h3>
                                        <span className="text-stone-400 text-xs">{new Date(order.orderTime).toLocaleString()}</span>
                                    </div>
                                    <div className="flex items-center gap-2">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${STATUS_BADGE[order.status] || 'bg-stone-100 text-stone-600'}`}>
                      {order.status.replace(/_/g, ' ')}
                    </span>
                                        {order.validTransitions?.includes('CANCELLED') && (
                                            <button
                                                onClick={() => handleCancel(order.id)}
                                                disabled={cancelOrder.isPending}
                                                className="px-2 py-0.5 bg-transparent border border-rose-500 text-rose-500 rounded text-xs cursor-pointer transition-colors hover:bg-rose-500 hover:text-white disabled:opacity-50"
                                            >
                                                Cancel
                                            </button>
                                        )}
                                    </div>
                                </div>

                                <div className="border-t border-b border-stone-100 py-2 mb-2">
                                    {order.items.map((item, i) => (
                                        <div key={i} className="flex justify-between py-0.5 text-stone-500 text-sm">
                                            <span>{item.name} &times; {item.quantity}</span>
                                            <span>${(item.price * item.quantity).toFixed(2)}</span>
                                        </div>
                                    ))}
                                </div>

                                <div className="flex justify-between items-center text-sm">
                                    <span className="text-stone-400">Delivery: {order.deliveryAddress}</span>
                                    <span className="font-semibold text-stone-800">Total: ${order.totalAmount.toFixed(2)}</span>
                                </div>
                            </div>
                        ))}
                    </div>

                    {hasNextPage && (
                        <button
                            onClick={() => fetchNextPage()}
                            disabled={isFetchingNextPage}
                            className="block mx-auto mt-6 px-8 py-2 bg-transparent border border-stone-300 rounded text-stone-500 text-sm cursor-pointer transition-colors hover:border-orange-600 hover:text-orange-600 disabled:opacity-50"
                        >
                            {isFetchingNextPage ? 'Loading...' : 'Load More'}
                        </button>
                    )}
                </>
            )}
        </div>
    )
}