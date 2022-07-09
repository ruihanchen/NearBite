import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import api from '../api/axios';
import styles from './Cart.module.css';
 
function Cart() {
  const { cartItems, removeFromCart, clearCart } = useCart();
  const [deliveryAddress, setDeliveryAddress] = useState('');
  const [placing, setPlacing] = useState(false);
  const navigate = useNavigate();
 
  const total = cartItems.reduce(
    (sum, item) => sum + item.price * item.quantity, 0
  );
 
  const handlePlaceOrder = async () => {
    if (!deliveryAddress.trim()) {
      alert('Please enter a delivery address');
      return;
    }
 
    setPlacing(true);
    try {
      await api.post('/orders', { deliveryAddress });
      await clearCart();
      alert('Order placed!');
      navigate('/');
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to place order');
    } finally {
      setPlacing(false);
    }
  };
 
  if (cartItems.length === 0) {
    return (
      <div className={styles.empty}>
        <h2>Your cart is empty</h2>
        <p>Browse restaurants and add some food!</p>
      </div>
    );
  }
 
  return (
    <div className={styles.container}>
      <h2>Your Cart</h2>
 
      <div className={styles.items}>
        {cartItems.map(item => (
          <div key={item.menuItemId} className={styles.item}>
            <div className={styles.itemInfo}>
              <h3>{item.name}</h3>
              <p>Qty: {item.quantity} × ${item.price.toFixed(2)}</p>
            </div>
            <div className={styles.itemRight}>
              <span className={styles.subtotal}>
                ${(item.price * item.quantity).toFixed(2)}
              </span>
              <button
                className={styles.removeBtn}
                onClick={() => removeFromCart(item.menuItemId)}
              >
                Remove
              </button>
            </div>
          </div>
        ))}
      </div>
 
      <div className={styles.footer}>
        <div className={styles.total}>
          Total: <strong>${total.toFixed(2)}</strong>
        </div>
 
        <input
          type="text"
          placeholder="Delivery address"
          value={deliveryAddress}
          onChange={(e) => setDeliveryAddress(e.target.value)}
          className={styles.addressInput}
        />
 
        <button
          className={styles.orderBtn}
          onClick={handlePlaceOrder}
          disabled={placing}
        >
          {placing ? 'Placing...' : 'Place Order'}
        </button>
      </div>
    </div>
  );
}
 
export default Cart;