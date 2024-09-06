import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import styles from './Navbar.module.css'
 
export default function Navbar() {
  const { user, logout } = useAuth()
  const { cartCount } = useCart()
  const navigate = useNavigate()
  const { pathname } = useLocation()
 
  const handleLogout = () => {
    logout()
    navigate('/')
  }
 
  const linkClass = (path: string) =>
    `${styles.link} ${pathname === path ? styles.active : ''}`
 
  return (
    <nav className={styles.navbar}>
      <Link to="/" className={styles.brand}>NearBite</Link>
      <div className={styles.links}>
        {user ? (
          <>
            {user.role === 'OWNER' && (
              <Link to="/dashboard" className={linkClass('/dashboard')}>Dashboard</Link>
            )}
            <Link to="/favorites" className={linkClass('/favorites')}>Favorites</Link>
            <Link to="/orders" className={linkClass('/orders')}>My Orders</Link>
            <Link to="/cart" className={linkClass('/cart')}>
              Cart{cartCount > 0 && <span className={styles.badge}>{cartCount}</span>}
            </Link>
            <span className={styles.greeting}>Hi, {user.email.split('@')[0]}</span>
            <button onClick={handleLogout} className={styles.logoutBtn}>Logout</button>
          </>
        ) : (
          <Link to="/login" className={linkClass('/login')}>Login</Link>
        )}
      </div>
    </nav>
  )
}