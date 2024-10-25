import { Link } from 'react-router-dom'
import { useFavoriteRestaurants, useToggleFavorite } from '../hooks/queries'
import RestaurantCard from '../components/RestaurantCard'
import Spinner from '../components/Spinner'
 
export default function Favorites() {
  const { data: restaurants = [], isLoading } = useFavoriteRestaurants()
  const toggleFavorite = useToggleFavorite()
 
  if (isLoading) return <Spinner />
 
  return (
    <div className="max-w-4xl mx-auto p-6">
      <h2 className="text-xl font-semibold text-stone-800 mb-6">My Favorites</h2>
 
      {restaurants.length === 0 ? (
        <div className="text-center py-12">
          <div className="text-5xl mb-3">♡</div>
          <p className="text-stone-400 mb-6">No favorites yet. Tap the heart on any restaurant to save it here!</p>
          <Link to="/" className="inline-block px-6 py-2.5 bg-orange-600 text-white rounded font-semibold no-underline hover:bg-orange-700 transition-colors">
            Browse Restaurants
          </Link>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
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