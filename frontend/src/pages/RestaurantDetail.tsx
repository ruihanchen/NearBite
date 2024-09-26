import { useState, useEffect, FormEvent } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import client, { getErrorMessage } from '../api/client'
import type { RestaurantResponse, MenuItemResponse, ReviewResponse } from '../api/types'
import { DEFAULT_CENTER } from '../constants/location'
import styles from './RestaurantDetail.module.css'
import Spinner from '../components/Spinner'
 
function haversine(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const R = 3959
  const dLat = ((lat2 - lat1) * Math.PI) / 180
  const dLng = ((lng2 - lng1) * Math.PI) / 180
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos((lat1 * Math.PI) / 180) *
      Math.cos((lat2 * Math.PI) / 180) *
      Math.sin(dLng / 2) *
      Math.sin(dLng / 2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return R * c
}
 
export default function RestaurantDetail() {
  const { id } = useParams<{ id: string }>()
  const { user } = useAuth()
  const { addToCart } = useCart()
  const navigate = useNavigate()
  const [restaurant, setRestaurant] = useState<RestaurantResponse | null>(null)
  const [menuItems, setMenuItems] = useState<MenuItemResponse[]>([])
  const [reviews, setReviews] = useState<ReviewResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [addedItems, setAddedItems] = useState<Record<number, boolean>>({})
  const [isFavorited, setIsFavorited] = useState(false)
 
  const [rating, setRating] = useState(0)
  const [comment, setComment] = useState('')
  const [submitting, setSubmitting] = useState(false)
 
  useEffect(() => {
    fetchData()
  }, [id])
 
  useEffect(() => {
    if (user) checkFavorite()
  }, [user, id])
 
  const fetchData = async () => {
    try {
      const [restRes, menuRes, reviewRes] = await Promise.all([
        client.get<RestaurantResponse>(`/restaurants/${id}`),
        client.get<MenuItemResponse[]>(`/menu/restaurant/${id}`),
        client.get<ReviewResponse[]>(`/reviews/restaurant/${id}`),
      ])
      setRestaurant(restRes.data)
      setMenuItems(menuRes.data)
      setReviews(reviewRes.data)
    } catch (err) {
      console.error('Failed to load restaurant', err)
    } finally {
      setLoading(false)
    }
  }
 
  const checkFavorite = async () => {
    try {
      const res = await client.get<{ favorited: boolean }>(`/favorites/${id}`)
      setIsFavorited(res.data.favorited)
    } catch {
      // not logged in or error (ignore)
    }
  }
 
  const handleToggleFavorite = async () => {
    try {
      const res = await client.post<{ favorited: boolean }>(`/favorites/${id}`)
      setIsFavorited(res.data.favorited)
    } catch (err) {
      console.error('Failed to toggle favorite', err)
    }
  }
 
  const handleAddToCart = async (menuItemId: number) => {
    if (!user) {
      navigate('/login')
      return
    }
 
    try {
      await addToCart(menuItemId, 1)
      setAddedItems((prev) => ({ ...prev, [menuItemId]: true }))
      setTimeout(() => {
        setAddedItems((prev) => ({ ...prev, [menuItemId]: false }))
      }, 2000)
    } catch (err) {
      toast.error(getErrorMessage(err))
    }
  }
 
  const handleSubmitReview = async (e: FormEvent) => {
    e.preventDefault()
    if (rating === 0) {
      toast.error('Please select a rating')
      return
    }
 
    setSubmitting(true)
    try {
      const res = await client.post<ReviewResponse>('/reviews', {
        restaurantId: Number(id),
        rating,
        comment,
      })
      setReviews((prev) => [res.data, ...prev])
      setRating(0)
      setComment('')
      toast.success('Review posted!')
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setSubmitting(false)
    }
  }
 
  if (loading) return <Spinner />
  if (!restaurant) return <div className={styles.loading}>Restaurant not found</div>
 
  const distance = haversine(
    DEFAULT_CENTER[0],
    DEFAULT_CENTER[1],
    restaurant.latitude,
    restaurant.longitude,
  )
  const eta = Math.round(15 + distance * 5)
 
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div className={styles.titleRow}>
          <h1>{restaurant.name}</h1>
          {user && (
            <button className={styles.heartBtn} onClick={handleToggleFavorite}>
              {isFavorited ? '♥' : '♡'}
            </button>
          )}
        </div>
        {restaurant.cuisineType && (
          <span className={styles.cuisine}>{restaurant.cuisineType}</span>
        )}
        <p className={styles.eta}>
          {distance.toFixed(1)} mi · {eta}-{eta + 10} min delivery
        </p>
        {restaurant.description && (
          <p className={styles.description}>{restaurant.description}</p>
        )}
        {restaurant.address && <p className={styles.address}>{restaurant.address}</p>}
      </div>
 
      <h2 className={styles.menuTitle}>Menu</h2>
 
      {menuItems.length === 0 ? (
        <p>No menu items yet</p>
      ) : (
        <div className={styles.menuGrid}>
          {menuItems.map((item) => (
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
 
      <h2 className={styles.reviewsTitle}>Reviews</h2>
 
      {user && (
        <form onSubmit={handleSubmitReview} className={styles.reviewForm}>
          <div className={styles.ratingPicker}>
            {[1, 2, 3, 4, 5].map((n) => (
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
          {reviews.map((review) => (
            <div key={review.id} className={styles.reviewCard}>
              <div className={styles.reviewHeader}>
                <span className={styles.reviewAuthor}>
                  {review.userFirstName || 'Anonymous'}
                </span>
                <span className={styles.reviewRating}>{'⭐'.repeat(review.rating)}</span>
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
  )
}