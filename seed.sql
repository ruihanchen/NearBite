-- NearBite seed data
-- all passwords: password123

TRUNCATE users, restaurants, menu_items, orders, order_items, reviews RESTART IDENTITY CASCADE;

-- users
INSERT INTO users (email, password, first_name, last_name, role) VALUES
('ruihan@berkeley.edu', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'ruihan', 'chen', 'CUSTOMER'),
('matt@berkeley.edu', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'matt', 'chen', 'CUSTOMER'),
('carlos@gordo.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Carlos', 'Reyes', 'OWNER'),
('annie@sliver.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Annie', 'Park', 'OWNER'),
('kai@immthai.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Kai', 'Suthep', 'OWNER'),
('yuki@sushisho.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Yuki', 'Tanaka', 'OWNER');

-- restaurants (coordinates from google maps)
INSERT INTO restaurants (name, description, address, phone_number, latitude, longitude, cuisine_type, owner_id) VALUES
('Gordo Taqueria', 'Best burritos on College Ave since 1977', '2966 College Ave, Berkeley', '(510) 849-4592', 37.8558, -122.2530, 'MEXICAN', 3),
('Sliver Pizza', 'One topping, one choice, always delicious', '2132 Center St, Berkeley', '(510) 356-4044', 37.8697, -122.2691, 'ITALIAN', 4),
('Imm Thai Street Food', 'Authentic Thai street food near campus', '2068 University Ave, Berkeley', '(510) 868-9559', 37.8716, -122.2680, 'THAI', 5),
('Sushi Sho', 'Fresh sushi and ramen bowls', '1974 Shattuck Ave, Berkeley', '(510) 649-0273', 37.8722, -122.2688, 'JAPANESE', 6);

-- gordo menu
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
('Super Burrito', 'Rice, beans, meat, cheese, sour cream, guac, salsa', 10.50, true, 1),
('Regular Burrito', 'Rice, beans, meat, salsa', 8.75, true, 1),
('Chicken Quesadilla', 'Grilled flour tortilla with chicken and cheese', 9.25, true, 1),
('Carne Asada Tacos', 'Three tacos with grilled steak, onions, cilantro', 11.00, true, 1),
('Chips & Guacamole', 'House-made guac with fresh tortilla chips', 5.50, true, 1),
('Horchata', 'Traditional Mexican rice drink', 3.25, true, 1);

-- sliver menu
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
('Cheese Slice', 'NY style cheese pizza slice', 3.75, true, 2),
('Daily Special Slice', 'Ask about today''s topping', 4.50, true, 2),
('Whole Cheese Pizza', '18 inch NY style cheese pizza', 19.00, true, 2),
('Caesar Salad', 'Romaine, parmesan, croutons, house dressing', 7.50, true, 2),
('Garlic Knots', 'Six baked knots with garlic butter', 4.50, true, 2);

-- imm thai menu
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
('Pad Thai', 'Rice noodles, egg, bean sprouts, peanuts', 13.50, true, 3),
('Green Curry', 'Coconut milk, bamboo, basil, bell peppers', 14.75, true, 3),
('Basil Fried Rice', 'Jasmine rice with basil, chilies, garlic', 12.50, true, 3),
('Tom Yum Soup', 'Hot and sour soup with shrimp, mushrooms', 8.50, true, 3),
('Mango Sticky Rice', 'Sweet coconut sticky rice with fresh mango', 7.00, true, 3),
('Thai Iced Tea', 'Classic Thai tea with condensed milk', 4.50, true, 3);

-- sushi sho menu
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
('Salmon Nigiri (2pc)', 'Fresh Atlantic salmon over sushi rice', 6.50, true, 4),
('California Roll', 'Crab, avocado, cucumber, sesame', 8.00, true, 4),
('Spicy Tuna Roll', 'Tuna, spicy mayo, cucumber, tobiko', 9.50, true, 4),
('Tonkotsu Ramen', 'Pork bone broth, chashu, egg, nori, scallions', 14.00, true, 4),
('Chicken Katsu Don', 'Breaded chicken cutlet over rice with egg', 12.50, true, 4),
('Edamame', 'Steamed soybeans with sea salt', 4.50, true, 4);

-- reviews
INSERT INTO reviews (user_id, restaurant_id, rating, comment, created_at) VALUES
(1, 1, 5, 'Best burritos near campus, been coming here since freshman year', '2022-07-15 12:30:00'),
(1, 2, 4, 'Always solid, wish they had more than one topping though', '2022-07-18 19:00:00'),
(1, 3, 5, 'Pad thai is incredible, mango sticky rice is a must', '2022-07-20 18:30:00'),
(2, 1, 4, 'Super burrito is huge, great value for the price', '2022-07-16 13:00:00'),
(2, 3, 5, 'My go-to for Thai food, green curry is perfect', '2022-07-22 19:15:00'),
(2, 4, 4, 'Tonkotsu ramen is legit, would come back for sure', '2022-07-25 20:00:00');
