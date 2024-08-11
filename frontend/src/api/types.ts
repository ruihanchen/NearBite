export interface LoginResponse {
  token: string
  tokenType: string
  userId: number
  email: string
  role: string
}
 
export interface RegisterResponse {
  userId: number
  email: string
  role: string
}
 
export interface BalanceResponse {
  balance: number
}
 
export interface User {
  id: number
  email: string
  role: string
}