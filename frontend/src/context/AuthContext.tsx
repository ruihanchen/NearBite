import { createContext, useState, useContext, useEffect, ReactNode } from 'react'
import client from '../api/client'
import type { LoginResponse, User } from '../api/types'
 
interface RegisterData {
  email: string
  password: string
  firstName: string
  lastName: string
  role: string
}
 
interface AuthContextType {
  user: User | null
  loading: boolean
  login: (email: string, password: string) => Promise<User>
  register: (data: RegisterData) => Promise<User>
  logout: () => void
}
 
const AuthContext = createContext<AuthContextType | null>(null)
 
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
 
  useEffect(() => {
    const token = localStorage.getItem('token')
    const savedUser = localStorage.getItem('user')
    if (token && savedUser) {
      try {
        setUser(JSON.parse(savedUser))
      } catch {
        localStorage.removeItem('user')
      }
    }
    setLoading(false)
  }, [])
 
  const login = async (email: string, password: string): Promise<User> => {
    const res = await client.post<LoginResponse>('/auth/login', { email, password })
    const { token, userId, role } = res.data
    localStorage.setItem('token', token)
    const userData: User = { id: userId, email, role }
    localStorage.setItem('user', JSON.stringify(userData))
    setUser(userData)
    return userData
  }
 
  const register = async (data: RegisterData): Promise<User> => {
    await client.post('/auth/register', data)
    return login(data.email, data.password)
  }
 
  const logout = () => {
    // don't await, logout UX shouldn't depend on server reachability; token expires anyway
    client.post('/auth/logout').catch(() => {})
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
  }
 
  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
 
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return context
}