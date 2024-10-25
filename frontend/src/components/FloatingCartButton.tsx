import { useNavigate, useLocation } from 'react-router-dom'
import { useCart } from '../context/CartContext'
 
export default function FloatingCartButton() {
  const { cartCount } = useCart()
  const navigate = useNavigate()
  const { pathname } = useLocation()
 
  if (cartCount === 0 || pathname === '/cart') return null
 
  return (
    <button
      aria-label={`View cart, ${cartCount} items`}
      className="fixed bottom-8 right-8 w-14 h-14 rounded-full bg-orange-600 text-white border-none text-2xl cursor-pointer shadow-lg flex items-center justify-center transition-all z-50 hover:bg-orange-700 hover:scale-105 active:scale-95"
      onClick={() => navigate('/cart')}
    >
      🛒
      <span className="absolute -top-1 -right-1 bg-teal-600 text-white text-xs font-bold min-w-[20px] h-5 rounded-full flex items-center justify-center px-1">
        {cartCount}
      </span>
    </button>
  )
}