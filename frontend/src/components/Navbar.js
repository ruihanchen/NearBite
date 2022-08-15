import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import styles from './Navbar.module.css';
 
function Navbar() {
  const { user, logout } = useAuth();
  const { cartCount } = useCart();
  const navigate = useNavigate();
 
  const handleLogout = () => {
    logout();
    navigate('/');
  };
 
  return (
    <nav className={styles.navbar}>
      <Link to="/" className={styles.brand}>NearBite</Link>
      <div className={styles.links}>
        {user ? (
          <>
            {user.role === 'OWNER' && (
              <Link to="/dashboard" className={styles.link}>Dashboard</Link>
            )}
            <Link to="/favorites" className={styles.link}>Favorites</Link>
            <Link to="/orders" className={styles.link}>My Orders</Link>
            <Link to="/cart" className={styles.link}>
              Cart{cartCount > 0 && <span className={styles.badge}>{cartCount}</span>}
            </Link>
            <span className={styles.greeting}>Hi, {user.email.split('@')[0]}</span>
            <button onClick={handleLogout} className={styles.logoutBtn}>Logout</button>
          </>
        ) : (
          <Link to="/login" className={styles.link}>Login</Link>
        )}
      </div>
    </nav>
  );
}
 
export default Navbar;