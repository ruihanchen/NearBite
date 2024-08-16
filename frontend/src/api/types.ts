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

// backend uses @JsonInclude(NON_NULL): absent field ≠ null field
export interface RestaurantResponse {
  id: number
  name: string
  description?: string
  address?: string
  phoneNumber?: string
  latitude: number
  longitude: number
  cuisineType?: string
  distance?: number
  averageRating?: number
}
 
export interface MenuItemResponse {
  id: number
  name: string
  description?: string
  price: number
  imgUrl?: string
  available: boolean
  restaurantId: number
}
 
export interface ReviewResponse {
  id: number
  userId: number
  userFirstName?: string
  restaurantId: number
  rating: number
  comment?: string
  createdAt: string
}