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
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [addedItems, setAddedItems] = useState({});
 
  // review form
  const [rating, setRating] = useState(0);
  const [comment, setComment] = useState('');
  const [submitting, setSubmitting] = useState(false);
 
  useEffect(() => {
    fetchData();
  }, [id]);
 
  const fetchData = async () => {
    try {
      const [restRes, menuRes, reviewRes] = await Promise.all([
        api.get(`/restaurants/${id}`),
        api.get(`/menu/restaurant/${id}`),
        api.get(`/reviews/restaurant/${id}`)
      ]);
      setRestaurant(restRes.data);
      setMenuItems(menuRes.data);
      setReviews(reviewRes.data);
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
 
  const handleSubmitReview = async (e) => {
    e.preventDefault();
    if (rating === 0) {
      alert('Please select a rating');
      return;
    }
 
    setSubmitting(true);
    try {
      const res = await api.post('/reviews', {
        restaurantId: Number(id),
        rating,
        comment
      });
      setReviews(prev => [res.data, ...prev]);
      setRating(0);
      setComment('');
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to submit review');
    } finally {
      setSubmitting(false);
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
 
      {/* reviews section */}
      <h2 className={styles.reviewsTitle}>Reviews</h2>
 
      {user && (
        <form onSubmit={handleSubmitReview} className={styles.reviewForm}>
          <div className={styles.ratingPicker}>
            {[1, 2, 3, 4, 5].map(n => (
              <button
                key={n}
                type="button"
                className={`${styles.starBtn} ${n <= rating ? styles.starActive : ''}`}
                onClick={() => setRating(n)}
              >
                ⭐
              </button>
            ))}
          </div>
          <textarea
            placeholder="Write a review (optional)"
            value={comment}
            onChange={(e) => setComment(e.target.value)}
            className={styles.commentInput}
            rows={3}
          />
          <button type="submit" className={styles.submitReview} disabled={submitting}>
            {submitting ? 'Posting...' : 'Post Review'}
          </button>
        </form>
      )}
 
      {reviews.length === 0 ? (
        <p className={styles.noReviews}>No reviews yet</p>
      ) : (
        <div className={styles.reviewList}>
          {reviews.map(review => (
            <div key={review.id} className={styles.reviewCard}>
              <div className={styles.reviewHeader}>
                <span className={styles.reviewAuthor}>
                  {review.userFirstName || 'Anonymous'}
                </span>
                <span className={styles.reviewRating}>
                  {'⭐'.repeat(review.rating)}
                </span>
              </div>
              {review.comment && (
                <p className={styles.reviewComment}>{review.comment}</p>
              )}
              <span className={styles.reviewDate}>
                {new Date(review.createdAt).toLocaleDateString()}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
 
export default RestaurantDetail;