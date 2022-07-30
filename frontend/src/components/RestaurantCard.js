import { Link } from 'react-router-dom';
import styles from './RestaurantCard.module.css';
 
function RestaurantCard({ restaurant }) {
  // rough ETA: 15min prep + 5min per mile
  const eta = Math.round(15 + restaurant.distance * 5);
 
  return (
    <Link to={`/restaurant/${restaurant.id}`} className={styles.card}>
      <div className={styles.info}>
        <div className={styles.header}>
          <h3>{restaurant.name}</h3>
          {restaurant.averageRating && (
            <span className={styles.rating}>
              ⭐ {restaurant.averageRating.toFixed(1)}
            </span>
          )}
        </div>
        {restaurant.cuisineType && (
          <span className={styles.cuisine}>{restaurant.cuisineType}</span>
        )}
        {restaurant.description && (
          <p className={styles.description}>{restaurant.description}</p>
        )}
        <p className={styles.distance}>
          {restaurant.distance.toFixed(1)} mi · {eta}-{eta + 10} min
        </p>
      </div>
    </Link>
  );
}
 
export default RestaurantCard;