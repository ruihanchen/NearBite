import { useState } from 'react'
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet'
import { Link } from 'react-router-dom'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { useAuth } from '../context/AuthContext'
import { useNearbyRestaurants, useFavoriteIds, useToggleFavorite } from '../hooks/queries'
import RestaurantCard from '../components/RestaurantCard'
import Spinner from '../components/Spinner'
import { DEFAULT_CENTER } from '../constants/location'
 
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png'
import markerIcon from 'leaflet/dist/images/marker-icon.png'
import markerShadow from 'leaflet/dist/images/marker-shadow.png'
 
// leaflet's default icon path breaks in bundled environments
delete (L.Icon.Default.prototype as any)._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
})
 
const CUISINE_OPTIONS = [
  'ALL', 'AMERICAN', 'CHINESE', 'MEXICAN', 'ITALIAN',
  'JAPANESE', 'INDIAN', 'THAI', 'KOREAN', 'MEDITERRANEAN',
] as const
 
export default function Home() {
  const { user } = useAuth()
  const { data: restaurants = [], isLoading } = useNearbyRestaurants()
  const { data: favoriteIds = new Set<number>() } = useFavoriteIds(!!user)
  const toggleFavorite = useToggleFavorite()
 
  const [searchQuery, setSearchQuery] = useState('')
  const [cuisineFilter, setCuisineFilter] = useState('ALL')
 
  const filtered = restaurants.filter((r) => {
    const matchesCuisine = cuisineFilter === 'ALL' || r.cuisineType === cuisineFilter
    const matchesSearch = !searchQuery || r.name.toLowerCase().includes(searchQuery.toLowerCase())
    return matchesCuisine && matchesSearch
  })
 
  return (
    <div className="flex flex-col flex-1">
      <div
        className="relative py-16 text-center text-white overflow-hidden bg-cover bg-center"
        style={{ backgroundImage: 'url(/hero.jpg)', backgroundColor: '#292524' }}
      >
        <div className="absolute inset-0 bg-stone-900/60" />
        <div className="relative z-10">
          <h1 className="text-4xl font-bold mb-1">🍔 NearBite</h1>
          <p className="text-stone-200 text-lg">Discover great food nearby</p>
        </div>
      </div>

      <div className="flex flex-col lg:flex-row flex-1">

        <div className="w-full lg:w-1/3 lg:overflow-y-auto lg:h-[calc(100vh-4rem)] p-4 lg:p-6">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3 mb-4">
            <h2 className="text-xl font-semibold text-stone-800">Restaurants Near You</h2>
            <div className="flex gap-2 w-full sm:w-auto">
              <input
                type="text"
                placeholder="Search..."
                aria-label="Search restaurants"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="flex-1 sm:w-40 px-3 py-2 border border-stone-300 rounded text-sm focus:outline-none focus:border-orange-600 transition-colors"
              />
              <select
                value={cuisineFilter}
                onChange={(e) => setCuisineFilter(e.target.value)}
                aria-label="Filter by cuisine"
                className="px-3 py-2 border border-stone-300 rounded text-sm cursor-pointer"
              >
                {CUISINE_OPTIONS.map((c) => (
                  <option key={c} value={c}>
                    {c === 'ALL' ? 'All Cuisines' : c.charAt(0) + c.slice(1).toLowerCase()}
                  </option>
                ))}
              </select>
            </div>
          </div>
 
          {isLoading ? (
            <Spinner />
          ) : filtered.length === 0 ? (
            <p className="text-center py-12 text-stone-400">No restaurants found matching your search</p>
          ) : (
            <div className="flex flex-col gap-3">
              {filtered.map((r) => (
                <RestaurantCard
                  key={r.id}
                  restaurant={r}
                  isFavorited={favoriteIds.has(r.id)}
                  onToggleFavorite={user ? (id) => toggleFavorite.mutate(id) : null}
                />
              ))}
            </div>
          )}
        </div>

        <div className="hidden lg:block lg:flex-1 lg:sticky lg:top-14 lg:h-[calc(100vh-3.5rem)]">
          <MapContainer center={DEFAULT_CENTER} zoom={14} className="h-full w-full">
            <TileLayer
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
              url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
            />
            {filtered.map((r) => (
              <Marker key={r.id} position={[r.latitude, r.longitude]}>
                <Popup>
                  <strong>{r.name}</strong>
                  <br />
                  {r.averageRating && <>⭐ {r.averageRating.toFixed(1)} &middot; </>}
                  {r.distance?.toFixed(1)} mi
                  <br />
                  <Link to={`/restaurant/${r.id}`}>View Menu</Link>
                </Popup>
              </Marker>
            ))}
          </MapContainer>
        </div>
      </div>
    </div>
  )
}