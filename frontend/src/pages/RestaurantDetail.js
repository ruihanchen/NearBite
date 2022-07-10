import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import api from '../api/axios';
import styles from './RestaurantDetail.module.css';
 
function RestaurantDetail() {
  const { id } = useParams();
  const { user } = useAuth();
  const { addToCart } = useCart();
  const navigate = useNavigate();
  const [restaurant, setRestaurant] = useState(null);
  const [menuItems, setMenuItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [addedItems, setAddedItems] = useState({});
 
  useEffect(() => {
    fetchData();
  }, [id]);
 
  const fetchData = async () => {
    try {
      const [restRes, menuRes] = await Promise.all([
        api.get(`/restaurants/${id}`),
        api.get(`/menu/restaurant/${id}`)
      ]);
      setRestaurant(restRes.data);
      setMenuItems(menuRes.data);
    } catch (err) {
      console.error('Failed to load restaurant', err);
    } finally {
      setLoading(false);
    }
  };
 
  const handleAddToCart = async (menuItemId) => {
    if (!user) {
      navigate('/login');
      return;
    }
 
    try {
      await addToCart(menuItemId, 1);
      setAddedItems(prev => ({ ...prev, [menuItemId]: true }));
      setTimeout(() => {
        setAddedItems(prev => ({ ...prev, [menuItemId]: false }));
      }, 2000);
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to add to cart');
    }
  };
 
  if (loading) return <div className={styles.loading}>Loading...</div>;
  if (!restaurant) return <div className={styles.loading}>Restaurant not found</div>;
 
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>{restaurant.name}</h1>
        {restaurant.cuisineType && (
          <span className={styles.cuisine}>{restaurant.cuisineType}</span>
        )}
        {restaurant.description && (
          <p className={styles.description}>{restaurant.description}</p>
        )}
        {restaurant.address && (
          <p className={styles.address}>{restaurant.address}</p>
        )}
      </div>
 
      <h2 className={styles.menuTitle}>Menu</h2>
 
      {menuItems.length === 0 ? (
        <p>No menu items yet</p>
      ) : (
        <div className={styles.menuGrid}>
          {menuItems.map(item => (
            <div key={item.id} className={styles.menuCard}>
              <div className={styles.menuInfo}>
                <h3>{item.name}</h3>
                {item.description && <p>{item.description}</p>}
                <span className={styles.price}>${item.price.toFixed(2)}</span>
              </div>
              <button
                className={`${styles.addBtn} ${addedItems[item.id] ? styles.added : ''}`}
                onClick={() => handleAddToCart(item.id)}
                disabled={addedItems[item.id]}
              >
                {addedItems[item.id] ? 'Added ✓' : 'Add to Cart'}
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
 
export default RestaurantDetail;