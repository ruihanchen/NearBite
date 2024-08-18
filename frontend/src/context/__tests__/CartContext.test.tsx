import { renderHook, waitFor, act } from '@testing-library/react'
import { ReactNode } from 'react'
import { CartProvider, useCart } from '../CartContext'
import { AuthProvider } from '../AuthContext'
import client from '../../api/client'
import { vi, describe, it, expect, beforeEach } from 'vitest'
 
vi.mock('../../api/client', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
  getErrorMessage: vi.fn(() => 'error'),
}))
 
vi.mock('react-hot-toast', () => ({
  default: { error: vi.fn(), success: vi.fn() },
}))
 
function wrapper({ children }: { children: ReactNode }) {
  return (
    <AuthProvider>
      <CartProvider>{children}</CartProvider>
    </AuthProvider>
  )
}
 
describe('CartContext', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.clearAllMocks()
  })
 
  it('has empty cart when no user is logged in', () => {
    const { result } = renderHook(() => useCart(), { wrapper })
 
    expect(result.current.cartItems).toEqual([])
    expect(result.current.cartCount).toBe(0)
  })
 
  it('calculates cart count as sum of quantities', async () => {
    localStorage.setItem('token', 'test-token')
    localStorage.setItem('user', JSON.stringify({ id: 1, email: 'test@test.com', role: 'CUSTOMER' }))
 
    vi.mocked(client.get).mockResolvedValueOnce({
      data: [
        { menuItemId: 1, name: 'Pad Thai', price: 13.50, quantity: 2 },
        { menuItemId: 2, name: 'Green Curry', price: 14.75, quantity: 3 },
      ],
    })
 
    const { result } = renderHook(() => useCart(), { wrapper })
 
    await waitFor(() => {
      expect(result.current.cartCount).toBe(5)
    })
 
    expect(result.current.cartItems).toHaveLength(2)
  })
 
  it('addToCart updates cart items and count', async () => {
    localStorage.setItem('token', 'test-token')
    localStorage.setItem('user', JSON.stringify({ id: 1, email: 'test@test.com', role: 'CUSTOMER' }))
 
    // initial fetch returns empty cart
    vi.mocked(client.get).mockResolvedValueOnce({ data: [] })
 
    const { result } = renderHook(() => useCart(), { wrapper })
 
    await waitFor(() => {
      expect(result.current.cartCount).toBe(0)
    })
 
    // addToCart: API succeeds, then refetch returns updated cart
    vi.mocked(client.post).mockResolvedValueOnce({ data: {} })
    vi.mocked(client.get).mockResolvedValueOnce({
      data: [{ menuItemId: 1, name: 'Pad Thai', price: 13.50, quantity: 1 }],
    })
 
    await act(async () => {
      await result.current.addToCart(1, 1)
    })
 
    await waitFor(() => {
      expect(result.current.cartCount).toBe(1)
      expect(result.current.cartItems).toHaveLength(1)
    })
  })
})