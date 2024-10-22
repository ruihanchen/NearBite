import { useState, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import client, { getErrorMessage } from '../api/client'
import type { BalanceResponse } from '../api/types'
import styles from './Cart.module.css'

export default function Cart() {
    const { user } = useAuth()
    const { cartItems, isUpdating, updateQuantity, removeFromCart, clearCart } = useCart()
    const [deliveryAddress, setDeliveryAddress] = useState('')
    const [placing, setPlacing] = useState(false)
    const [balance, setBalance] = useState<number | null>(null)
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

    useEffect(() => {
        fetchBalance()
    }, [])

    const fetchBalance = async () => {
        try {
            const res = await client.get<BalanceResponse>('/wallet/balance')
            setBalance(res.data.balance)
        } catch (err: unknown) {
            console.error('Failed to fetch balance', err)
        }
    }

    const total = cartItems.reduce(
        (sum, item) => sum + item.price * item.quantity, 0,
    )

    const insufficientBalance = balance !== null && balance < total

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

    const handleTopUp = async (amount: number) => {
        try {
            const res = await client.post<BalanceResponse>('/wallet/topup', { amount })
            setBalance(res.data.balance)
            setShowTopUp(false)
            setCustomAmount('')
            toast.success(`Added $${amount} to balance`)
        } catch (err: unknown) {
            toast.error(getErrorMessage(err))
        }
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
            await clearCart()
            await fetchBalance()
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
            <div className={styles.empty}>
                <div className={styles.emptyIcon}>🛒</div>
                <h2>Your cart is empty</h2>
                <p>Browse restaurants and add some food!</p>
                <Link to="/" className={styles.browseBtn}>Browse Restaurants</Link>
            </div>
        )
    }

    return (
        <div className={styles.container}>
            <h2>Your Cart</h2>

            <div className={styles.items}>
                {cartItems.map((item) => (
                    <div key={item.menuItemId} className={styles.item}>
                        <div className={styles.itemInfo}>
                            <h3>{item.name}</h3>
                            <span className={styles.unitPrice}>${item.price.toFixed(2)} each</span>
                        </div>
                        <div className={styles.itemRight}>
                            <div className={styles.qtyControls}>
                                <button
                                    className={styles.qtyBtn}
                                    disabled={isUpdating}
                                    onClick={() => handleQuantityChange(item.menuItemId, item.quantity - 1)}
                                >
                                    −
                                </button>
                                <span className={styles.qty}>{item.quantity}</span>
                                <button
                                    className={styles.qtyBtn}
                                    disabled={isUpdating}
                                    onClick={() => handleQuantityChange(item.menuItemId, item.quantity + 1)}
                                >
                                    +
                                </button>
                            </div>
                            <span className={styles.subtotal}>
                ${(item.price * item.quantity).toFixed(2)}
              </span>
                        </div>
                    </div>
                ))}
            </div>

            <div className={styles.footer}>
                <div className={styles.totalRow}>
                    <span className={styles.total}>Total: <strong>${total.toFixed(2)}</strong></span>
                    <span className={styles.balance}>
            Balance: ${balance !== null ? balance.toFixed(2) : '...'}
                        <button
                            className={styles.topUpToggle}
                            onClick={() => setShowTopUp(!showTopUp)}
                        >
              Top Up
            </button>
          </span>
                </div>

                {insufficientBalance && (
                    <div className={styles.warning}>
                        Insufficient balance. Please top up to place your order.
                    </div>
                )}

                {showTopUp && (
                    <div className={styles.topUpSection}>
                        <div className={styles.presetAmounts}>
                            {[20, 50, 100].map((amt) => (
                                <button
                                    key={amt}
                                    className={styles.presetBtn}
                                    onClick={() => handleTopUp(amt)}
                                >
                                    +${amt}
                                </button>
                            ))}
                        </div>
                        <div className={styles.customTopUp}>
                            <input
                                type="number"
                                placeholder="Custom amount (max $200)"
                                value={customAmount}
                                onChange={(e) => setCustomAmount(e.target.value)}
                                className={styles.customInput}
                                min="1"
                                max="200"
                            />
                            <button className={styles.customBtn} onClick={handleCustomTopUp}>
                                Add
                            </button>
                        </div>
                    </div>
                )}

                <input
                    type="text"
                    placeholder="Delivery address"
                    value={deliveryAddress}
                    onChange={(e) => setDeliveryAddress(e.target.value)}
                    className={styles.addressInput}
                />

                <button
                    className={styles.orderBtn}
                    onClick={handlePlaceOrder}
                    disabled={placing || insufficientBalance}
                >
                    {placing ? 'Placing...' : insufficientBalance ? 'Insufficient Balance' : 'Place Order'}
                </button>
            </div>
        </div>
    )
}