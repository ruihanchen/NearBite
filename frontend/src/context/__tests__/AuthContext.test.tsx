import { renderHook, act } from '@testing-library/react'
import { AuthProvider, useAuth } from '../AuthContext'
import client from '../../api/client'
import { vi, describe, it, expect, beforeEach } from 'vitest'
 
vi.mock('../../api/client', () => ({
  default: {
    post: vi.fn(),
    get: vi.fn(),
  },
}))
 
describe('AuthContext', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.clearAllMocks()
  })
 
  it('login stores user in state and localStorage', async () => {
    vi.mocked(client.post).mockResolvedValueOnce({
      data: { token: 'jwt-123', userId: 1, email: 'alice@test.com', role: 'CUSTOMER' },
    })
 
    const { result } = renderHook(() => useAuth(), { wrapper: AuthProvider })
 
    await act(async () => {
      await result.current.login('alice@test.com', 'password')
    })
 
    expect(result.current.user).toEqual({ id: 1, email: 'alice@test.com', role: 'CUSTOMER' })
    expect(localStorage.getItem('token')).toBe('jwt-123')
    expect(JSON.parse(localStorage.getItem('user')!)).toEqual({
      id: 1, email: 'alice@test.com', role: 'CUSTOMER',
    })
  })
 
  it('logout clears user and localStorage', async () => {
    localStorage.setItem('token', 'existing-token')
    localStorage.setItem('user', JSON.stringify({ id: 1, email: 'alice@test.com', role: 'CUSTOMER' }))
    vi.mocked(client.post).mockResolvedValue({ data: {} })
 
    const { result } = renderHook(() => useAuth(), { wrapper: AuthProvider })
 
    // wait for initial useEffect to restore user
    await act(async () => {})
 
    expect(result.current.user).not.toBeNull()
 
    act(() => {
      result.current.logout()
    })
 
    expect(result.current.user).toBeNull()
    expect(localStorage.getItem('token')).toBeNull()
    expect(localStorage.getItem('user')).toBeNull()
  })
 
  it('restores user from localStorage on mount', async () => {
    const savedUser = { id: 2, email: 'bob@test.com', role: 'OWNER' }
    localStorage.setItem('token', 'saved-token')
    localStorage.setItem('user', JSON.stringify(savedUser))
 
    const { result } = renderHook(() => useAuth(), { wrapper: AuthProvider })
 
    await act(async () => {})
 
    expect(result.current.user).toEqual(savedUser)
    expect(result.current.loading).toBe(false)
  })
 
  it('starts with no user when localStorage is empty', async () => {
    const { result } = renderHook(() => useAuth(), { wrapper: AuthProvider })
 
    await act(async () => {})
 
    expect(result.current.user).toBeNull()
    expect(result.current.loading).toBe(false)
  })
})