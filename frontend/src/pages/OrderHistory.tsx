import { useState } from 'react'
import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'
import { getErrorMessage } from '../api/client'
import { useUserOrders, useCancelOrder } from '../hooks/queries'
import { useOrderWebSocket } from '../hooks/useOrderWebSocket'
import { STATUS_BADGE } from '../constants/order'
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
    AlertDialogTrigger,
} from '../components/ui/alert-dialog'
import Spinner from '../components/Spinner'

export default function OrderHistory() {
    const { data, isLoading, fetchNextPage, hasNextPage, isFetchingNextPage } = useUserOrders()
    const cancelOrder = useCancelOrder()
    const [cancellingId, setCancellingId] = useState<number | null>(null)
    useOrderWebSocket('user')

    const orders = data?.pages.flatMap(page => page.content) ?? []

    const handleCancel = (orderId: number) => {
        setCancellingId(orderId)
        cancelOrder.mutate(orderId, {
            onSettled: () => setCancellingId(null),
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
                                        {order.canCancel && (
                                            <AlertDialog>
                                                <AlertDialogTrigger asChild>
                                                    <button
                                                        disabled={cancellingId === order.id}
                                                        className="px-2 py-0.5 bg-transparent border border-rose-500 text-rose-500 rounded text-xs cursor-pointer transition-colors hover:bg-rose-500 hover:text-white disabled:opacity-50"
                                                    >
                                                        Cancel
                                                    </button>
                                                </AlertDialogTrigger>
                                                <AlertDialogContent>
                                                    <AlertDialogHeader>
                                                        <AlertDialogTitle>Cancel this order?</AlertDialogTitle>
                                                        <AlertDialogDescription>Your balance will be refunded.</AlertDialogDescription>
                                                    </AlertDialogHeader>
                                                    <AlertDialogFooter>
                                                        <AlertDialogCancel>Keep Order</AlertDialogCancel>
                                                        <AlertDialogAction onClick={() => handleCancel(order.id)}>
                                                            Yes, Cancel
                                                        </AlertDialogAction>
                                                    </AlertDialogFooter>
                                                </AlertDialogContent>
                                            </AlertDialog>
                                        )}
                                    </div>
                                </div>

                                <div className="border-t border-b border-stone-100 py-2 mb-2">
                                    {order.items.map((item) => (
                                        <div key={item.menuItemId} className="flex justify-between py-0.5 text-stone-500 text-sm">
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