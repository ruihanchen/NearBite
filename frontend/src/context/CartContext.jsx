import { createContext, useState, useContext, useEffect, useCallback } from 'react';
import { useAuth } from './AuthContext';
import api from '../api/client';
 
const CartContext = createContext(null);
 
export function CartProvider({ children }) {
  const [cartItems, setCartItems] = useState([]);
  const { user } = useAuth();
 
  const fetchCart = useCallback(async () => {
    if (!user) {
      setCartItems([]);
      return;
    }
    try {
      const res = await api.get('/cart');
      setCartItems(res.data);
    } catch (err) {
      console.error('Failed to fetch cart', err);
    }
  }, [user]);
 
  useEffect(() => {
    fetchCart();
  }, [fetchCart]);
 
  const addToCart = async (menuItemId, quantity = 1) => {
    await api.post('/cart/add', { menuItemId, quantity });
    await fetchCart();
  };
 
  const updateQuantity = async (menuItemId, quantity) => {
    await api.put(`/cart/update/${menuItemId}?quantity=${quantity}`);
    await fetchCart();
  };
 
  const removeFromCart = async (menuItemId) => {
    await api.delete(`/cart/remove/${menuItemId}`);
    await fetchCart();
  };
 
  const clearCart = async () => {
    await api.delete('/cart/clear');
    setCartItems([]);
  };
 
  const cartCount = cartItems.reduce((sum, item) => sum + item.quantity, 0);
 
  return (
    <CartContext.Provider value={{ cartItems, cartCount, addToCart, updateQuantity, removeFromCart, clearCart, fetchCart }}>
      {children}
    </CartContext.Provider>
  );
}
 
export function useCart() {
  return useContext(CartContext);
}