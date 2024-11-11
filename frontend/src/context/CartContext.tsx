import { createContext, useState, useContext, useEffect, useCallback, ReactNode } from 'react'
import toast from 'react-hot-toast'
import { useAuth } from './AuthContext'
import client from '../api/client'
import type { CartItemResponse } from '../api/types'

interface CartContextType {
    cartItems: CartItemResponse[]
    cartCount: number
    addToCart: (menuItemId: number, quantity?: number) => Promise<void>
    updateQuantity: (menuItemId: number, quantity: number) => Promise<void>
    removeFromCart: (menuItemId: number) => Promise<void>
    clearCart: () => Promise<void>
    fetchCart: () => Promise<void>
}

const CartContext = createContext<CartContextType | null>(null)

export function CartProvider({ children }: { children: ReactNode }) {
    const [cartItems, setCartItems] = useState<CartItemResponse[]>([])
    const { user } = useAuth()

    const fetchCart = useCallback(async () => {
        if (!user) {
            setCartItems([])
            return
        }
        try {
            const res = await client.get<CartItemResponse[]>('/cart')
            setCartItems(res.data)
        } catch {
            toast.error('Failed to load cart')
        }
    }, [user])

    useEffect(() => {
        fetchCart()
    }, [fetchCart])

    const addToCart = async (menuItemId: number, quantity = 1) => {
        await client.post('/cart/add', { menuItemId, quantity })
        await fetchCart()
    }

    const updateQuantity = async (menuItemId: number, quantity: number) => {
        // optimistic: update local state immediately so UI feels instant
        setCartItems(items => items.map(item =>
            item.menuItemId === menuItemId ? { ...item, quantity } : item,
        ))

        try {
            await client.put(`/cart/update/${menuItemId}?quantity=${quantity}`)
        } catch (err) {
            await fetchCart() // rollback by re-syncing from server
            throw err
        }
    }

    const removeFromCart = async (menuItemId: number) => {
        // optimistic: remove from local state immediately
        setCartItems(items => items.filter(item => item.menuItemId !== menuItemId))

        try {
            await client.delete(`/cart/remove/${menuItemId}`)
        } catch (err) {
            await fetchCart()
            throw err
        }
    }

    const clearCart = async () => {
        await client.delete('/cart/clear')
        setCartItems([])
    }

    const cartCount = cartItems.reduce((sum, item) => sum + item.quantity, 0)

    return (
        <CartContext.Provider value={{ cartItems, cartCount, addToCart, updateQuantity, removeFromCart, clearCart, fetchCart }}>
            {children}
        </CartContext.Provider>
    )
}

export function useCart() {
    const context = useContext(CartContext)
    if (!context) {
        throw new Error('useCart must be used within CartProvider')
    }
    return context
}