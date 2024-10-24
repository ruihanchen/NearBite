import { useState } from 'react'
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet'
import { Link } from 'react-router-dom'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { useAuth } from '../context/AuthContext'
import { useNearbyRestaurants, useFavoriteIds, useToggleFavorite } from '../hooks/queries'
import RestaurantCard from '../components/RestaurantCard'
import Spinner from '../components/Spinner'
import styles from './Home.module.css'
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
    <div className={styles.home}>
      <div className={styles.hero}>
        <h1>🍔 NearBite</h1>
        <p>Discover great food nearby</p>
      </div>
 
      <div className={styles.mapWrapper}>
        <MapContainer center={DEFAULT_CENTER} zoom={14} className={styles.map}>
          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />
          {filtered.map((r) => (
            <Marker key={r.id} position={[r.latitude, r.longitude]}>
              <Popup>
                <strong>{r.name}</strong>
                <br />
                {r.averageRating && <>⭐ {r.averageRating.toFixed(1)} · </>}
                {r.distance?.toFixed(1)} mi
                <br />
                <Link to={`/restaurant/${r.id}`}>View Menu</Link>
              </Popup>
            </Marker>
          ))}
        </MapContainer>
      </div>
 
      <div className={styles.listSection}>
        <div className={styles.listHeader}>
          <h2>Restaurants Near You</h2>
          <div className={styles.filters}>
            <input
              type="text"
              placeholder="Search restaurants..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className={styles.searchInput}
            />
            <select
              value={cuisineFilter}
              onChange={(e) => setCuisineFilter(e.target.value)}
              className={styles.filterSelect}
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
          <p className={styles.noResults}>No restaurants found matching your search</p>
        ) : (
          <div className={styles.cardGrid}>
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
    </div>
  )
}