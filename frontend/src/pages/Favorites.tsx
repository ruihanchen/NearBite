import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import client from '../api/client'
import type { RestaurantResponse } from '../api/types'
import RestaurantCard from '../components/RestaurantCard'
import styles from './Favorites.module.css'
import Spinner from '../components/Spinner'
 
export default function Favorites() {
  const [restaurants, setRestaurants] = useState<RestaurantResponse[]>([])
  const [loading, setLoading] = useState(true)
 
  useEffect(() => {
    fetchFavorites()
  }, [])
 
  const fetchFavorites = async () => {
    try {
      const res = await client.get<RestaurantResponse[]>('/favorites/restaurants')
      setRestaurants(res.data)
    } catch (err) {
      console.error('Failed to load favorites', err)
    } finally {
      setLoading(false)
    }
  }
 
  const handleToggleFavorite = async (restaurantId: number) => {
    try {
      const res = await client.post<{ favorited: boolean }>(`/favorites/${restaurantId}`)
      if (!res.data.favorited) {
        setRestaurants((prev) => prev.filter((r) => r.id !== restaurantId))
      }
    } catch (err) {
      console.error('Failed to toggle favorite', err)
    }
  }
 
  if (loading) return <Spinner />
 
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
              onToggleFavorite={handleToggleFavorite}
            />
          ))}
        </div>
      )}
    </div>
  )
}