import { Link } from 'react-router-dom'
import { useFavoriteRestaurants, useToggleFavorite } from '../hooks/queries'
import RestaurantCard from '../components/RestaurantCard'
import styles from './Favorites.module.css'
import Spinner from '../components/Spinner'
 
export default function Favorites() {
  const { data: restaurants = [], isLoading } = useFavoriteRestaurants()
  const toggleFavorite = useToggleFavorite()
 
  if (isLoading) return <Spinner />
 
  return (
    <div className={styles.container}>
      <h2>My Favorites</h2>
 
      {restaurants.length === 0 ? (
        <div className={styles.empty}>
          <div className={styles.emptyIcon}>♡</div>
          <p>No favorites yet. Tap the heart on any restaurant to save it here!</p>
          <Link to="/" className={styles.browseBtn}>Browse Restaurants</Link>
        </div>
      ) : (
        <div className={styles.cardGrid}>
          {restaurants.map((r) => (
            <RestaurantCard
              key={r.id}
              restaurant={r}
              isFavorited={true}
              onToggleFavorite={(id) => toggleFavorite.mutate(id)}
            />
          ))}
        </div>
      )}
    </div>
  )
}