import { createContext, useState, useContext, useEffect, useCallback, ReactNode } from 'react'
import toast from 'react-hot-toast'
import { useAuth } from './AuthContext'
import client from '../api/client'
import type { CartItemResponse } from '../api/types'
 
interface CartContextType {
  cartItems: CartItemResponse[]
  cartCount: number
  isUpdating: boolean
  addToCart: (menuItemId: number, quantity?: number) => Promise<void>
  updateQuantity: (menuItemId: number, quantity: number) => Promise<void>
  removeFromCart: (menuItemId: number) => Promise<void>
  clearCart: () => Promise<void>
  fetchCart: () => Promise<void>
}
 
const CartContext = createContext<CartContextType | null>(null)
 
export function CartProvider({ children }: { children: ReactNode }) {
  const [cartItems, setCartItems] = useState<CartItemResponse[]>([])
  const [isUpdating, setIsUpdating] = useState(false)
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
    if (isUpdating) return
    setIsUpdating(true)
    try {
      await client.post('/cart/add', { menuItemId, quantity })
      await fetchCart()
    } finally {
      setIsUpdating(false)
    }
  }
 
  const updateQuantity = async (menuItemId: number, quantity: number) => {
    if (isUpdating) return
    setIsUpdating(true)
    try {
      await client.put(`/cart/update/${menuItemId}?quantity=${quantity}`)
      await fetchCart()
    } finally {
      setIsUpdating(false)
    }
  }
 
  const removeFromCart = async (menuItemId: number) => {
    if (isUpdating) return
    setIsUpdating(true)
    try {
      await client.delete(`/cart/remove/${menuItemId}`)
      await fetchCart()
    } finally {
      setIsUpdating(false)
    }
  }
 
  const clearCart = async () => {
    await client.delete('/cart/clear')
    setCartItems([])
  }
 
  const cartCount = cartItems.reduce((sum, item) => sum + item.quantity, 0)
 
  return (
    <CartContext.Provider value={{ cartItems, cartCount, isUpdating, addToCart, updateQuantity, removeFromCart, clearCart, fetchCart }}>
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