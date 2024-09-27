import { useNavigate, useLocation } from 'react-router-dom'
import { useCart } from '../context/CartContext'
import styles from './FloatingCartButton.module.css'
 
export default function FloatingCartButton() {
  const { cartCount } = useCart()
  const navigate = useNavigate()
  const { pathname } = useLocation()
 
  if (cartCount === 0 || pathname === '/cart') return null
 
  return (
    <button className={styles.fab} onClick={() => navigate('/cart')}>
      🛒
      <span className={styles.badge}>{cartCount}</span>
    </button>
  )
}