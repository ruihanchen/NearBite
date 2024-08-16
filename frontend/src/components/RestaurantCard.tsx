import { Link } from 'react-router-dom'
import type { RestaurantResponse } from '../api/types'
import styles from './RestaurantCard.module.css'
 
interface Props {
  restaurant: RestaurantResponse
  isFavorited: boolean
  onToggleFavorite: ((id: number) => void) | null
}
 
export default function RestaurantCard({ restaurant, isFavorited, onToggleFavorite }: Props) {
  const eta = restaurant.distance
    ? Math.round(15 + restaurant.distance * 5)
    : null
 
  return (
    <Link to={`/restaurant/${restaurant.id}`} className={styles.card}>
      <div className={styles.info}>
        <div className={styles.header}>
          <h3>{restaurant.name}</h3>
          <div className={styles.headerRight}>
            {restaurant.averageRating && (
              <span className={styles.rating}>
                ⭐ {restaurant.averageRating.toFixed(1)}
              </span>
            )}
            {onToggleFavorite && (
              <button
                className={styles.heartBtn}
                onClick={(e) => {
                  e.preventDefault()
                  e.stopPropagation()
                  onToggleFavorite(restaurant.id)
                }}
              >
                {isFavorited ? '♥' : '♡'}
              </button>
            )}
          </div>
        </div>
        {restaurant.cuisineType && (
          <span className={styles.cuisine}>{restaurant.cuisineType}</span>
        )}
        {restaurant.description && (
          <p className={styles.description}>{restaurant.description}</p>
        )}
        {restaurant.distance != null && (
          <p className={styles.distance}>
            {restaurant.distance.toFixed(1)} mi{eta && <> · {eta}-{eta + 10} min</>}
          </p>
        )}
      </div>
    </Link>
  )
}