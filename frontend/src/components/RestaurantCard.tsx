import { Link } from 'react-router-dom'
import type { RestaurantResponse } from '../api/types'
 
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
    <Link
      to={`/restaurant/${restaurant.id}`}
      className="block bg-white rounded-lg p-4 shadow-card no-underline text-inherit transition-all hover:shadow-card-hover hover:-translate-y-0.5"
    >
      <div className="flex justify-between items-center mb-1">
        <h3 className="font-semibold text-stone-800">{restaurant.name}</h3>
        <div className="flex items-center gap-1.5">
          {restaurant.averageRating && (
            <span className="text-sm font-semibold text-stone-700">
              ⭐ {restaurant.averageRating.toFixed(1)}
            </span>
          )}
          {onToggleFavorite && (
            <button
              aria-label={isFavorited ? 'Remove from favorites' : 'Add to favorites'}
              className="bg-transparent border-none text-xl cursor-pointer text-orange-600 p-0 leading-none transition-transform active:scale-125"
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
        <span className="inline-block bg-stone-100 px-2 py-0.5 rounded text-xs text-stone-500 mb-2">
          {restaurant.cuisineType}
        </span>
      )}
      {restaurant.description && (
        <p className="text-stone-400 text-sm mb-2">{restaurant.description}</p>
      )}
      {restaurant.distance != null && (
        <p className="text-orange-600 text-sm font-semibold">
          {restaurant.distance.toFixed(1)} mi{eta && <> &middot; {eta}-{eta + 10} min</>}
        </p>
      )}
    </Link>
  )
}