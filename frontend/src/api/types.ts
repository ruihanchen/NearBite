// no codegen — backend DTO changes won't surface at compile time, must sync manually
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
 
export interface MenuItemPayload {
  name: string
  description?: string
  price: number
  available: boolean
  restaurantId: number
}
 
export interface ReviewPayload {
  restaurantId: number
  rating: number
  comment?: string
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
 
export interface CartItemResponse {
  menuItemId: number
  name: string
  price: number
  quantity: number
  imgUrl?: string
  restaurantId: number
  restaurantName: string
}
 
export interface OrderResponse {
  id: number
  userId: number
  restaurantId: number
  restaurantName: string
  status: string
  totalAmount: number
  deliveryAddress: string
  orderTime: string
  items: OrderItemInfo[]
  validTransitions: string[]
}
 
export interface OrderItemInfo {
  menuItemId: number
  name: string
  quantity: number
  price: number
}
 
// WebSocket message shape for order status updates
export interface OrderStatusUpdate {
  orderId: number
  oldStatus: string
  newStatus: string
  userId: number
}

export interface PageResponse<T> {
  content: T[]
  totalPages: number
  totalElements: number
  number: number
  last: boolean
}