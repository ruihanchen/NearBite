import { useState, FormEvent } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { getErrorMessage } from '../api/client'
import { useRestaurantDetail, useIsFavorited, useToggleFavorite, useSubmitReview } from '../hooks/queries'
import { DEFAULT_CENTER } from '../constants/location'
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '../components/ui/alert-dialog'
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
  const { addToCart, cartItems, clearCart } = useCart()
  const navigate = useNavigate()
 
  const { data, isLoading } = useRestaurantDetail(id!)
  const { data: isFavorited = false } = useIsFavorited(id!, !!user)
  const toggleFavorite = useToggleFavorite()
  const submitReview = useSubmitReview(id!)
 
  const [addedItems, setAddedItems] = useState<Record<number, boolean>>({})
  const [rating, setRating] = useState(0)
  const [comment, setComment] = useState('')
  const [pendingItemId, setPendingItemId] = useState<number | null>(null)
 
  const doAddToCart = async (menuItemId: number) => {
    try {
      await addToCart(menuItemId, 1)
      setAddedItems((prev) => ({ ...prev, [menuItemId]: true }))
      setTimeout(() => {
        setAddedItems((prev) => ({ ...prev, [menuItemId]: false }))
      }, 2000)
    } catch (err: unknown) {
      toast.error(getErrorMessage(err))
    }
  }
 
  const handleAddToCart = (menuItemId: number) => {
    if (!user) {
      navigate('/login')
      return
    }
 
    // cross-restaurant: open dialog instead of adding directly
    if (cartItems.length > 0 && cartItems[0].restaurantId !== Number(id)) {
      setPendingItemId(menuItemId)
      return
    }
 
    doAddToCart(menuItemId)
  }
 
  const handleSwitchRestaurant = async () => {
    if (pendingItemId === null) return
    const itemId = pendingItemId
    try {
      await clearCart()
      await doAddToCart(itemId)
    } catch (err: unknown) {
      toast.error(getErrorMessage(err))
    }
  }
 
  const handleSubmitReview = (e: FormEvent) => {
    e.preventDefault()
    if (rating === 0) {
      toast.error('Please select a rating')
      return
    }
 
    submitReview.mutate(
      { restaurantId: Number(id), rating, comment: comment || undefined },
      {
        onSuccess: () => {
          setRating(0)
          setComment('')
          toast.success('Review posted!')
        },
        onError: (err) => toast.error(getErrorMessage(err)),
      },
    )
  }
 
  if (isLoading) return <Spinner />
  if (!data?.restaurant) return <div className="text-center py-12 text-stone-500">Restaurant not found</div>
 
  const { restaurant, menuItems, reviews } = data
 
  const distance = haversine(DEFAULT_CENTER[0], DEFAULT_CENTER[1], restaurant.latitude, restaurant.longitude)
  const eta = Math.round(15 + distance * 5)
 
  return (
    <div className="max-w-3xl mx-auto p-6">
      <div className="mb-8">
        <div className="flex justify-between items-center">
          <h1 className="text-2xl font-bold text-stone-800">{restaurant.name}</h1>
          {user && (
            <button
              aria-label={isFavorited ? 'Remove from favorites' : 'Add to favorites'}
              className="bg-transparent border-none text-2xl cursor-pointer text-orange-600"
              onClick={() => toggleFavorite.mutate(Number(id))}
            >
              {isFavorited ? '♥' : '♡'}
            </button>
          )}
        </div>
        {restaurant.cuisineType && (
          <span className="inline-block bg-stone-100 px-2.5 py-0.5 rounded text-sm text-stone-500 mt-1">
            {restaurant.cuisineType}
          </span>
        )}
        <p className="text-orange-600 font-semibold text-sm mt-1">
          {distance.toFixed(1)} mi &middot; {eta}-{eta + 10} min delivery
        </p>
        {restaurant.description && <p className="text-stone-500 mt-2">{restaurant.description}</p>}
        {restaurant.address && <p className="text-stone-400 text-sm mt-1">{restaurant.address}</p>}
      </div>
 
      <h2 className="text-lg font-semibold text-stone-800 mb-4 pb-2 border-b border-stone-200">Menu</h2>
 
      {menuItems.length === 0 ? (
        <p className="text-stone-400">No menu items yet</p>
      ) : (
        <div className="flex flex-col gap-3">
          {menuItems.map((item) => (
            <div key={item.id} className="flex justify-between items-center p-4 bg-white rounded-lg shadow-card transition-shadow hover:shadow-card-hover">
              <div className="flex items-center gap-4">
                {item.imgUrl && (
                  <img src={item.imgUrl} alt={item.name} className="w-16 h-16 rounded-lg object-cover" />
                )}
                <div>
                  <h3 className="font-semibold text-stone-800">{item.name}</h3>
                  {item.description && <p className="text-stone-500 text-sm mt-0.5">{item.description}</p>}
                  <span className="font-semibold text-stone-700 text-sm">${item.price.toFixed(2)}</span>
                </div>
              </div>
              <button
                className={`px-4 py-2 text-white border-none rounded cursor-pointer whitespace-nowrap text-sm font-medium transition-colors ${
                  addedItems[item.id]
                    ? 'bg-teal-600 hover:bg-teal-600'
                    : 'bg-orange-600 hover:bg-orange-700'
                }`}
                onClick={() => handleAddToCart(item.id)}
                disabled={addedItems[item.id]}
              >
                {addedItems[item.id] ? 'Added ✓' : 'Add to Cart'}
              </button>
            </div>
          ))}
        </div>
      )}
 
      {/* controlled dialog — opens programmatically when cross-restaurant add is detected */}
      <AlertDialog open={pendingItemId !== null} onOpenChange={(open) => { if (!open) setPendingItemId(null) }}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Switch restaurant?</AlertDialogTitle>
            <AlertDialogDescription>
              Your cart has items from another restaurant. This will clear your current cart.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Keep Cart</AlertDialogCancel>
            <AlertDialogAction onClick={handleSwitchRestaurant}>
              Clear &amp; Add
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
 
      <h2 className="text-lg font-semibold text-stone-800 mt-10 mb-4 pb-2 border-b border-stone-200">Reviews</h2>
 
      {user && (
        <form onSubmit={handleSubmitReview} className="mb-6 p-4 bg-white rounded-lg shadow-card">
          <div className="flex gap-1 mb-3">
            {[1, 2, 3, 4, 5].map((n) => (
              <button
                key={n}
                type="button"
                aria-label={`Rate ${n} star${n > 1 ? 's' : ''}`}
                className={`bg-transparent border-none text-xl cursor-pointer ${n <= rating ? 'opacity-100' : 'opacity-30'}`}
                onClick={() => setRating(n)}
              >
                ⭐
              </button>
            ))}
          </div>
          <textarea
            placeholder="Write a review (optional)"
            aria-label="Review comment"
            value={comment}
            onChange={(e) => setComment(e.target.value)}
            className="w-full px-3 py-2 border border-stone-300 rounded text-sm resize-y mb-2 focus:outline-none focus:border-orange-600"
            rows={3}
          />
          <button
            type="submit"
            disabled={submitReview.isPending}
            className="px-4 py-2 bg-orange-600 text-white border-none rounded text-sm cursor-pointer hover:bg-orange-700 disabled:bg-stone-300"
          >
            {submitReview.isPending ? 'Posting...' : 'Post Review'}
          </button>
        </form>
      )}
 
      {reviews.length === 0 ? (
        <p className="text-stone-400">No reviews yet</p>
      ) : (
        <div className="flex flex-col gap-3">
          {reviews.map((review) => (
            <div key={review.id} className="p-4 bg-white rounded-lg shadow-card">
              <div className="flex justify-between items-center mb-1">
                <span className="font-semibold text-stone-700">{review.userFirstName || 'Anonymous'}</span>
                <span className="text-sm">{'⭐'.repeat(review.rating)}</span>
              </div>
              {review.comment && <p className="text-stone-500 text-sm mb-1">{review.comment}</p>}
              <span className="text-stone-400 text-xs">{new Date(review.createdAt).toLocaleDateString()}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}