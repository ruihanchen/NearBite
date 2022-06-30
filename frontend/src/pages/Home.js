import { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import { Link } from 'react-router-dom';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import api from '../api/axios';
import RestaurantCard from '../components/RestaurantCard';
import styles from './Home.module.css';
 
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});
 
// default center: near Soda Hall, Berkeley
const DEFAULT_CENTER = [37.8755, -122.2588];
const DEFAULT_RADIUS = 5;
 
function Home() {
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
 
  useEffect(() => {
    fetchNearby();
  }, []);
 
  const fetchNearby = async () => {
    try {
      const res = await api.get('/restaurants/nearby', {
        params: {
          lat: DEFAULT_CENTER[0],
          lng: DEFAULT_CENTER[1],
          radius: DEFAULT_RADIUS
        }
      });
      setRestaurants(res.data);
    } catch (err) {
      console.error('Failed to fetch restaurants', err);
    } finally {
      setLoading(false);
    }
  };
 
  return (
    <div className={styles.home}>
      <div className={styles.mapWrapper}>
        <MapContainer
          center={DEFAULT_CENTER}
          zoom={14}
          className={styles.map}
        >
          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />
          {restaurants.map((r) => (
            <Marker key={r.id} position={[r.latitude, r.longitude]}>
              <Popup>
                <strong>{r.name}</strong>
                <br />
                {r.distance.toFixed(1)} miles away
                <br />
                <Link to={`/restaurant/${r.id}`}>View Menu</Link>
              </Popup>
            </Marker>
          ))}
        </MapContainer>
      </div>
 
      <div className={styles.listSection}>
        <h2>Restaurants Near You</h2>
        {loading ? (
          <p>Loading...</p>
        ) : restaurants.length === 0 ? (
          <p>No restaurants found nearby</p>
        ) : (
          <div className={styles.cardGrid}>
            {restaurants.map((r) => (
              <RestaurantCard key={r.id} restaurant={r} />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
 
export default Home;