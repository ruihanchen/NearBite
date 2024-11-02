import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import client, { getErrorMessage } from '../api/client'
import { useBalance, useTopUp } from '../hooks/queries'

export default function Cart() {
    const { user } = useAuth()
    const { cartItems, isUpdating, updateQuantity, removeFromCart, clearCart } = useCart()
    const { data: balance = null } = useBalance()
    const topUp = useTopUp()
    const queryClient = useQueryClient()
    const [deliveryAddress, setDeliveryAddress] = useState('')
    const [placing, setPlacing] = useState(false)
    const [showTopUp, setShowTopUp] = useState(false)
    const [customAmount, setCustomAmount] = useState('')
    const navigate = useNavigate()

    // persist across page refresh so a lost response doesn't bypass dedup
    const orderKeyStorage = `order-key-${user?.id}`
    const [idempotencyKey] = useState(() => {
        const stored = localStorage.getItem(orderKeyStorage)
        if (stored) return stored
        const key = crypto.randomUUID()
        localStorage.setItem(orderKeyStorage, key)
        return key
    })

    const total = cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0)
    const insufficientBalance = balance !== null && balance < total
    const isMixedCart = new Set(cartItems.map(i => i.restaurantId)).size > 1

    const handleQuantityChange = async (menuItemId: number, newQuantity: number) => {
        try {
            if (newQuantity <= 0) {
                await removeFromCart(menuItemId)
            } else {
                await updateQuantity(menuItemId, newQuantity)
            }
        } catch (err: unknown) {
            toast.error(getErrorMessage(err))
        }
    }

    const handleClearCart = async () => {
        try {
            await clearCart()
        } catch (err: unknown) {
            toast.error(getErrorMessage(err))
        }
    }

    const handleTopUp = (amount: number) => {
        topUp.mutate(amount, {
            onSuccess: () => {
                setShowTopUp(false)
                setCustomAmount('')
                toast.success(`Added $${amount} to balance`)
            },
            onError: (err) => toast.error(getErrorMessage(err)),
        })
    }

    const handleCustomTopUp = () => {
        const amount = parseFloat(customAmount)
        if (!amount || amount <= 0) {
            toast.error('Please enter a valid amount')
            return
        }
        if (amount > 200) {
            toast.error('Maximum top-up is $200')
            return
        }
        handleTopUp(amount)
    }

    const handlePlaceOrder = async () => {
        if (!deliveryAddress.trim()) {
            toast.error('Please enter a delivery address')
            return
        }

        setPlacing(true)
        try {
            await client.post('/orders', { deliveryAddress, idempotencyKey })
            localStorage.removeItem(orderKeyStorage)
            // order already succeeded; failure here is harmless, backend listener clears on its own
            clearCart().catch(() => {})
            queryClient.invalidateQueries({ queryKey: ['balance'] })
            queryClient.invalidateQueries({ queryKey: ['orders', 'user'] })
            toast.success('Order placed!')
            navigate('/orders')
        } catch (err: unknown) {
            toast.error(getErrorMessage(err))
        } finally {
            setPlacing(false)
        }
    }

    if (cartItems.length === 0) {
        return (
            <div className="text-center py-16 px-8">
                <div className="text-5xl mb-3">🛒</div>
                <h2 className="text-xl font-semibold text-stone-800 mb-2">Your cart is empty</h2>
                <p className="text-stone-400 mb-6">Browse restaurants and add some food!</p>
                <Link to="/" className="inline-block px-6 py-2.5 bg-orange-600 text-white rounded font-semibold no-underline hover:bg-orange-700 transition-colors">
                    Browse Restaurants
                </Link>
            </div>
        )
    }

    return (
        <div className="max-w-xl mx-auto p-6">
            <h2 className="text-xl font-semibold text-stone-800 mb-1">Your Cart</h2>
            {!isMixedCart && (
                <p className="text-stone-500 text-sm mb-4">{cartItems[0].restaurantName}</p>
            )}

            {isMixedCart && (
                <div className="bg-rose-50 text-rose-700 px-3 py-2 rounded text-sm mb-4">
                    Your cart has items from multiple restaurants.{' '}
                    <button className="bg-transparent border-none text-rose-700 underline cursor-pointer text-sm p-0" onClick={handleClearCart}>
                        Clear Cart
                    </button>
                </div>
            )}

            <div className="flex flex-col gap-3 mb-6">
                {cartItems.map((item) => (
                    <div key={item.menuItemId} className="flex justify-between items-center p-4 bg-white rounded-lg shadow-card">
                        <div>
                            <h3 className="font-semibold text-stone-800">{item.name}</h3>
                            <span className="text-stone-400 text-sm">${item.price.toFixed(2)} each</span>
                        </div>
                        <div className="flex items-center gap-4">
                            <div className="flex items-center gap-2">
                                <button
                                    disabled={isUpdating}
                                    onClick={() => handleQuantityChange(item.menuItemId, item.quantity - 1)}
                                    className="w-7 h-7 border border-stone-300 rounded bg-white flex items-center justify-center cursor-pointer text-base transition-colors hover:border-orange-600 hover:text-orange-600 active:scale-95"
                                >
                                    −
                                </button>
                                <span className="min-w-[20px] text-center font-semibold">{item.quantity}</span>
                                <button
                                    disabled={isUpdating}
                                    onClick={() => handleQuantityChange(item.menuItemId, item.quantity + 1)}
                                    className="w-7 h-7 border border-stone-300 rounded bg-white flex items-center justify-center cursor-pointer text-base transition-colors hover:border-orange-600 hover:text-orange-600 active:scale-95"
                                >
                                    +
                                </button>
                            </div>
                            <span className="font-semibold text-stone-800 min-w-[60px] text-right">
                ${(item.price * item.quantity).toFixed(2)}
              </span>
                        </div>
                    </div>
                ))}
            </div>

            <div className="border-t border-stone-200 pt-4">
                <div className="flex justify-between items-center mb-4">
                    <span className="text-lg text-stone-800">Total: <strong>${total.toFixed(2)}</strong></span>
                    <span className="text-sm text-stone-500 flex items-center gap-2">
            Balance: ${balance !== null ? balance.toFixed(2) : '...'}
                        <button
                            onClick={() => setShowTopUp(!showTopUp)}
                            className="px-2 py-0.5 bg-teal-600 text-white border-none rounded text-xs cursor-pointer hover:bg-teal-700 transition-colors"
                        >
              Top Up
            </button>
          </span>
                </div>

                {insufficientBalance && (
                    <div className="bg-rose-50 text-rose-700 px-3 py-2 rounded text-sm mb-3">
                        Insufficient balance. Please top up to place your order.
                    </div>
                )}

                {showTopUp && (
                    <div className="bg-stone-50 p-3 rounded-lg mb-4">
                        <div className="flex gap-2 mb-2">
                            {[20, 50, 100].map((amt) => (
                                <button
                                    key={amt}
                                    onClick={() => handleTopUp(amt)}
                                    className="flex-1 py-2 bg-white border border-teal-600 text-teal-600 rounded font-semibold cursor-pointer transition-colors hover:bg-teal-600 hover:text-white"
                                >
                                    +${amt}
                                </button>
                            ))}
                        </div>
                        <div className="flex gap-2">
                            <input
                                type="number"
                                placeholder="Custom amount (max $200)"
                                aria-label="Custom top-up amount"
                                value={customAmount}
                                onChange={(e) => setCustomAmount(e.target.value)}
                                className="flex-1 px-3 py-2 border border-stone-300 rounded text-sm"
                                min="1"
                                max="200"
                            />
                            <button onClick={handleCustomTopUp} className="px-4 py-2 bg-teal-600 text-white border-none rounded cursor-pointer hover:bg-teal-700">
                                Add
                            </button>
                        </div>
                    </div>
                )}

                <input
                    type="text"
                    placeholder="Delivery address"
                    aria-label="Delivery address"
                    value={deliveryAddress}
                    onChange={(e) => setDeliveryAddress(e.target.value)}
                    className="w-full px-3 py-2.5 border border-stone-300 rounded text-sm mb-3 focus:outline-none focus:border-orange-600 transition-colors"
                />

                <button
                    onClick={handlePlaceOrder}
                    disabled={placing || insufficientBalance || isMixedCart}
                    className="w-full py-3 bg-orange-600 text-white border-none rounded font-medium text-base cursor-pointer transition-colors hover:bg-orange-700 active:scale-[0.98] disabled:bg-stone-300 disabled:cursor-not-allowed disabled:transform-none"
                >
                    {placing ? 'Placing...' : insufficientBalance ? 'Insufficient Balance' : 'Place Order'}
                </button>
            </div>
        </div>
    )
}