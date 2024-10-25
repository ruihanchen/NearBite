import { useState, FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import axios from 'axios'
import { useAuth } from '../context/AuthContext'
 
export default function Login() {
  const [isRegister, setIsRegister] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [role, setRole] = useState('CUSTOMER')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const { login, register } = useAuth()
  const navigate = useNavigate()
 
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setSubmitting(true)
 
    try {
      if (isRegister) {
        await register({ email, password, firstName, lastName, role })
      } else {
        await login(email, password)
      }
      navigate('/')
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.data?.message) {
        setError(err.response.data.message)
      } else {
        setError('Something went wrong')
      }
    } finally {
      setSubmitting(false)
    }
  }
 
  const inputClass = 'w-full px-3 py-2.5 mb-3 border border-stone-300 rounded text-sm focus:outline-none focus:border-orange-600 transition-colors'
 
  return (
    <div className="flex justify-center items-center min-h-[calc(100vh-60px)] bg-stone-100">
      <div className="bg-white p-8 rounded-lg shadow-card w-full max-w-sm">
        <h2 className="text-xl font-semibold text-stone-800 mb-6">
          {isRegister ? 'Create Account' : 'Welcome Back'}
        </h2>
 
        {error && (
          <div className="bg-rose-50 text-rose-700 px-3 py-2 rounded text-sm mb-4">{error}</div>
        )}
 
        <form onSubmit={handleSubmit}>
          {isRegister && (
            <>
              <input
                type="text"
                placeholder="First Name"
                aria-label="First name"
                value={firstName}
                onChange={(e) => setFirstName(e.target.value)}
                className={inputClass}
              />
              <input
                type="text"
                placeholder="Last Name"
                aria-label="Last name"
                value={lastName}
                onChange={(e) => setLastName(e.target.value)}
                className={inputClass}
              />
            </>
          )}
 
          <input
            type="email"
            placeholder="Email"
            aria-label="Email address"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className={inputClass}
            required
          />
          <input
            type="password"
            placeholder="Password"
            aria-label="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className={inputClass}
            required
          />
 
          {isRegister && (
            <select
              value={role}
              onChange={(e) => setRole(e.target.value)}
              aria-label="Account type"
              className={inputClass}
            >
              <option value="CUSTOMER">Customer</option>
              <option value="OWNER">Restaurant Owner</option>
            </select>
          )}
 
          <button
            type="submit"
            disabled={submitting}
            className="w-full py-2.5 mt-1 bg-orange-600 text-white border-none rounded font-medium cursor-pointer transition-colors hover:bg-orange-700 active:scale-[0.98] disabled:bg-stone-300 disabled:cursor-not-allowed disabled:transform-none"
          >
            {isRegister ? 'Sign Up' : 'Log In'}
          </button>
        </form>
 
        <p className="mt-4 text-center text-stone-500 text-sm">
          {isRegister ? 'Already have an account? ' : "Don't have an account? "}
          <span
            className="text-orange-600 cursor-pointer font-semibold"
            onClick={() => { setIsRegister(!isRegister); setError('') }}
          >
            {isRegister ? 'Log In' : 'Sign Up'}
          </span>
        </p>
      </div>
    </div>
  )
}