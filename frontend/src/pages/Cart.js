import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import api from '../api/axios';
import styles from './Cart.module.css';
 
function Cart() {
  const { cartItems, updateQuantity, removeFromCart, clearCart } = useCart();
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
              <span className={styles.unitPrice}>${item.price.toFixed(2)} each</span>
            </div>
            <div className={styles.itemRight}>
              <div className={styles.qtyControls}>
                <button
                  className={styles.qtyBtn}
                  onClick={() => {
                    if (item.quantity <= 1) {
                      removeFromCart(item.menuItemId);
                    } else {
                      updateQuantity(item.menuItemId, item.quantity - 1);
                    }
                  }}
                >
                  −
                </button>
                <span className={styles.qty}>{item.quantity}</span>
                <button
                  className={styles.qtyBtn}
                  onClick={() => updateQuantity(item.menuItemId, item.quantity + 1)}
                >
                  +
                </button>
              </div>
              <span className={styles.subtotal}>
                ${(item.price * item.quantity).toFixed(2)}
              </span>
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