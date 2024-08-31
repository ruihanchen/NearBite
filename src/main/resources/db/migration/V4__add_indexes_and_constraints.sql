-- PostgreSQL doesn't auto-index FK source columns
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_restaurant_id ON orders(restaurant_id);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_menu_item_id ON order_items(menu_item_id);
CREATE INDEX idx_menu_items_restaurant_id ON menu_items(restaurant_id);
-- one restaurant per owner, one review per user per restaurant
-- (restaurant_id, user_id) order so the leftmost prefix covers findByRestaurantId
ALTER TABLE restaurants ADD CONSTRAINT uq_restaurants_owner_id UNIQUE(owner_id);
ALTER TABLE reviews ADD CONSTRAINT uq_reviews_restaurant_user UNIQUE(restaurant_id, user_id);
