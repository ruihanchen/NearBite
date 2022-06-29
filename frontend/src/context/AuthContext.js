import { createContext, useState, useContext, useEffect } from 'react';
import api from '../api/axios';
 
const AuthContext = createContext(null);
 
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
 
  // restore session from localStorage on mount
  useEffect(() => {
    const token = localStorage.getItem('token');
    const savedUser = localStorage.getItem('user');
    if (token && savedUser) {
      setUser(JSON.parse(savedUser));
    }
    setLoading(false);
  }, []);
 
  const login = async (email, password) => {
    const res = await api.post('/auth/login', { email, password });
    const { token, userId, role } = res.data;
    localStorage.setItem('token', token);
    const userData = { id: userId, email, role };
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
    return userData;
  };
 
  const register = async (data) => {
    await api.post('/auth/register', data);
    // after registering, log them in
    return login(data.email, data.password);
  };
 
  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };
 
  return (
    <AuthContext.Provider value={{ user, login, register, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
}
 
export function useAuth() {
  return useContext(AuthContext);
}