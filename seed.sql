-- NearBite seed data
-- all passwords: password123

TRUNCATE users, restaurants, menu_items, orders, order_items, reviews RESTART IDENTITY CASCADE;

-- ========== USERS ==========

-- customers
INSERT INTO users (email, password, first_name, last_name, role, balance) VALUES
                                                                              ('ruihan@berkeley.edu', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'ruihan', 'chen', 'CUSTOMER', 100.00),
                                                                              ('matt@berkeley.edu', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'matt', 'chen', 'CUSTOMER', 100.00);

-- owners (one per restaurant)
INSERT INTO users (email, password, first_name, last_name, role, balance) VALUES
                                                                     ('carlos@gordo.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Carlos', 'Reyes', 'OWNER', 0.00),
                                                                     ('annie@sliver.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Annie', 'Park', 'OWNER', 0.00),
                                                                     ('kai@immthai.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Kai', 'Suthep', 'OWNER', 0.00),
                                                                     ('yuki@sushisho.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Yuki', 'Tanaka', 'OWNER', 0.00),
                                                                     ('jenny@bobabliss.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Jenny', 'Liu', 'OWNER', 0.00),
                                                                     ('david@seoul.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'David', 'Park', 'OWNER', 0.00),
                                                                     ('wei@greatwall.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Wei', 'Zhang', 'OWNER', 0.00),
                                                                     ('marco@milano.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Marco', 'Rossi', 'OWNER', 0.00),
                                                                     ('kenji@masa.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Kenji', 'Ito', 'OWNER', 0.00),
                                                                     ('miguel@losamigos.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Miguel', 'Hernandez', 'OWNER', 0.00),
                                                                     ('linda@ashatea.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Linda', 'Wang', 'OWNER', 0.00),
                                                                     ('tony@beijing.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Tony', 'Li', 'OWNER', 0.00),
                                                                     ('priya@curryhouse.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Priya', 'Sharma', 'OWNER', 0.00),
                                                                     ('nina@thaitwo.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Nina', 'Phan', 'OWNER', 0.00),
                                                                     ('omar@medgrill.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Omar', 'Hassan', 'OWNER', 0.00),
                                                                     ('mike@topdog.com', '$2a$10$fBxx5ZjenYa3xdl0UopEveJZQ9DqVOfHM9EjTOy235D72C527Ylh6', 'Mike', 'Johnson', 'OWNER', 0.00);

-- ========== RESTAURANTS ==========

INSERT INTO restaurants (name, description, address, phone_number, latitude, longitude, cuisine_type, owner_id) VALUES
                                                                                                                    ('Gordo Taqueria', 'Best burritos on College Ave since 1977', '2966 College Ave, Berkeley', '(510) 849-4592', 37.8558, -122.2530, 'MEXICAN', 3),
                                                                                                                    ('Sliver Pizza', 'One topping, one choice, always delicious', '2132 Center St, Berkeley', '(510) 356-4044', 37.8697, -122.2691, 'ITALIAN', 4),
                                                                                                                    ('Imm Thai Street Food', 'Authentic Thai street food near campus', '2068 University Ave, Berkeley', '(510) 868-9559', 37.8716, -122.2680, 'THAI', 5),
                                                                                                                    ('Sushi Sho', 'Fresh sushi and ramen bowls', '1974 Shattuck Ave, Berkeley', '(510) 649-0273', 37.8722, -122.2688, 'JAPANESE', 6),
                                                                                                                    ('Boba Bliss', 'Handcrafted milk tea and fruit teas', '2519 Telegraph Ave, Berkeley', '(510) 229-8813', 37.8654, -122.2585, 'OTHER', 7),
                                                                                                                    ('Seoul Kitchen', 'Korean BBQ and comfort food', '2399 Durant Ave, Berkeley', '(510) 665-0190', 37.8672, -122.2574, 'KOREAN', 8),
                                                                                                                    ('Great Wall', 'Sichuan and Cantonese classics', '2190 Shattuck Ave, Berkeley', '(510) 843-7996', 37.8710, -122.2685, 'CHINESE', 9),
                                                                                                                    ('Café Milano', 'Coffee, pastries, and light bites', '2522 Bancroft Way, Berkeley', '(510) 644-3100', 37.8690, -122.2590, 'OTHER', 10),
                                                                                                                    ('Masa Ramen', 'Tonkotsu and miso ramen specialists', '2025 Center St, Berkeley', '(510) 926-8820', 37.8700, -122.2675, 'JAPANESE', 11),
                                                                                                                    ('Taqueria Los Amigos', 'Family recipes from Jalisco', '1790 San Pablo Ave, Berkeley', '(510) 524-1032', 37.8712, -122.2835, 'MEXICAN', 12),
                                                                                                                    ('Asha Tea House', 'Premium loose leaf teas and boba', '2086 University Ave, Berkeley', '(510) 549-5889', 37.8718, -122.2683, 'OTHER', 13),
                                                                                                                    ('Beijing Express', 'Quick and tasty northern Chinese food', '2512 Telegraph Ave, Berkeley', '(510) 845-1029', 37.8660, -122.2587, 'CHINESE', 14),
                                                                                                                    ('Curry House', 'North Indian curries and fresh naan', '1600 Euclid Ave, Berkeley', '(510) 848-1427', 37.8762, -122.2605, 'INDIAN', 15),
                                                                                                                    ('Thai Basil', 'Family-owned Thai since 2005', '1933 College Ave, Berkeley', '(510) 540-8282', 37.8580, -122.2538, 'THAI', 16),
                                                                                                                    ('Mediterranean Grill', 'Kebabs, falafel, and fresh pita', '2109 Shattuck Ave, Berkeley', '(510) 548-4040', 37.8705, -122.2690, 'MEDITERRANEAN', 17),
                                                                                                                    ('Top Dog', 'Berkeley''s legendary hot dog stand', '2534 Durant Ave, Berkeley', '(510) 843-5967', 37.8675, -122.2560, 'AMERICAN', 18);

-- ========== MENU ITEMS ==========

-- 1: Gordo Taqueria
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Super Burrito', 'Rice, beans, meat, cheese, sour cream, guac, salsa', 10.50, true, 1),
                                                                                ('Regular Burrito', 'Rice, beans, meat, salsa', 8.75, true, 1),
                                                                                ('Chicken Quesadilla', 'Grilled flour tortilla with chicken and cheese', 9.25, true, 1),
                                                                                ('Carne Asada Tacos', 'Three tacos with grilled steak, onions, cilantro', 11.00, true, 1),
                                                                                ('Chips & Guacamole', 'House-made guac with fresh tortilla chips', 5.50, true, 1),
                                                                                ('Veggie Burrito', 'Rice, beans, cheese, guac, pico de gallo', 9.00, true, 1),
                                                                                ('Horchata', 'Traditional Mexican rice drink', 3.25, true, 1);

-- 2: Sliver Pizza
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Cheese Slice', 'NY style cheese pizza slice', 3.75, true, 2),
                                                                                ('Daily Special Slice', 'Ask about today''s topping', 4.50, true, 2),
                                                                                ('Whole Cheese Pizza', '18 inch NY style cheese pizza', 19.00, true, 2),
                                                                                ('Caesar Salad', 'Romaine, parmesan, croutons, house dressing', 7.50, true, 2),
                                                                                ('Garlic Knots', 'Six baked knots with garlic butter', 4.50, true, 2),
                                                                                ('Pepperoni Slice', 'Classic pepperoni on NY style crust', 4.75, true, 2);

-- 3: Imm Thai Street Food
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Pad Thai', 'Rice noodles, egg, bean sprouts, peanuts', 13.50, true, 3),
                                                                                ('Green Curry', 'Coconut milk, bamboo, basil, bell peppers', 14.75, true, 3),
                                                                                ('Basil Fried Rice', 'Jasmine rice with basil, chilies, garlic', 12.50, true, 3),
                                                                                ('Tom Yum Soup', 'Hot and sour soup with shrimp, mushrooms', 8.50, true, 3),
                                                                                ('Mango Sticky Rice', 'Sweet coconut sticky rice with fresh mango', 7.00, true, 3),
                                                                                ('Papaya Salad', 'Shredded green papaya with lime chili dressing', 9.50, true, 3),
                                                                                ('Thai Iced Tea', 'Classic Thai tea with condensed milk', 4.50, true, 3);

-- 4: Sushi Sho
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Salmon Nigiri (2pc)', 'Fresh Atlantic salmon over sushi rice', 6.50, true, 4),
                                                                                ('California Roll', 'Crab, avocado, cucumber, sesame', 8.00, true, 4),
                                                                                ('Spicy Tuna Roll', 'Tuna, spicy mayo, cucumber, tobiko', 9.50, true, 4),
                                                                                ('Tonkotsu Ramen', 'Pork bone broth, chashu, egg, nori, scallions', 14.00, true, 4),
                                                                                ('Chicken Katsu Don', 'Breaded chicken cutlet over rice with egg', 12.50, true, 4),
                                                                                ('Edamame', 'Steamed soybeans with sea salt', 4.50, true, 4),
                                                                                ('Miso Soup', 'Tofu, wakame, scallions in dashi broth', 3.50, true, 4);

-- 5: Boba Bliss
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Classic Milk Tea', 'Black tea with milk and boba pearls', 5.50, true, 5),
                                                                                ('Taro Milk Tea', 'Creamy taro flavor with tapioca pearls', 6.00, true, 5),
                                                                                ('Matcha Latte', 'Japanese matcha with oat milk, iced or hot', 6.50, true, 5),
                                                                                ('Mango Green Tea', 'Fresh mango blended with jasmine green tea', 6.00, true, 5),
                                                                                ('Brown Sugar Boba Milk', 'Fresh milk with caramelized brown sugar boba', 6.75, true, 5),
                                                                                ('Strawberry Fruit Tea', 'Strawberry, lychee, and green tea', 5.75, true, 5),
                                                                                ('Egg Puff Waffle', 'Hong Kong style egg waffle, plain or with toppings', 4.50, true, 5);

-- 6: Seoul Kitchen
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Bulgogi Bowl', 'Marinated beef, rice, veggies, fried egg', 13.50, true, 6),
                                                                                ('Bibimbap', 'Mixed rice with vegetables, gochujang, fried egg', 12.50, true, 6),
                                                                                ('Korean Fried Chicken', 'Double fried wings with sweet chili glaze', 11.00, true, 6),
                                                                                ('Kimchi Jjigae', 'Spicy kimchi stew with pork and tofu', 12.00, true, 6),
                                                                                ('Japchae', 'Stir-fried glass noodles with vegetables', 10.50, true, 6),
                                                                                ('Tteokbokki', 'Spicy rice cakes in gochujang sauce', 8.50, true, 6),
                                                                                ('Korean Corn Dog', 'Cheese-filled corn dog with sugar coating', 5.00, true, 6);

-- 7: Great Wall
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Kung Pao Chicken', 'Diced chicken with peanuts, dried chilies', 13.00, true, 7),
                                                                                ('Mapo Tofu', 'Soft tofu in spicy Sichuan peppercorn sauce', 11.50, true, 7),
                                                                                ('Dan Dan Noodles', 'Sesame peanut sauce, minced pork, chili oil', 12.00, true, 7),
                                                                                ('Fried Rice', 'Egg, vegetables, choice of chicken or shrimp', 10.50, true, 7),
                                                                                ('Wonton Soup', 'Pork wontons in clear broth with bok choy', 8.50, true, 7),
                                                                                ('Spring Rolls (4pc)', 'Crispy rolls with pork and vegetable filling', 6.00, true, 7),
                                                                                ('Chow Mein', 'Stir-fried egg noodles with vegetables', 11.00, true, 7);

-- 8: Café Milano
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Espresso', 'Double shot of house espresso', 3.00, true, 8),
                                                                                ('Cappuccino', 'Espresso with steamed milk foam', 4.50, true, 8),
                                                                                ('Iced Latte', 'Espresso over ice with milk', 5.00, true, 8),
                                                                                ('Avocado Toast', 'Sourdough, smashed avocado, chili flakes, egg', 9.50, true, 8),
                                                                                ('Croissant', 'Butter croissant, baked fresh daily', 3.75, true, 8),
                                                                                ('Turkey Panini', 'Turkey, mozzarella, pesto, sun-dried tomato', 10.50, true, 8),
                                                                                ('Açaí Bowl', 'Blended açaí with granola, banana, berries', 11.00, true, 8);

-- 9: Masa Ramen
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Tonkotsu Ramen', 'Rich pork bone broth, chashu, ajitama egg', 15.00, true, 9),
                                                                                ('Miso Ramen', 'White miso broth, corn, butter, ground pork', 14.50, true, 9),
                                                                                ('Shoyu Ramen', 'Soy sauce broth, bamboo, nori, scallions', 14.00, true, 9),
                                                                                ('Spicy Tantanmen', 'Sesame chili broth, ground pork, bok choy', 15.50, true, 9),
                                                                                ('Gyoza (6pc)', 'Pan-fried pork dumplings', 7.50, true, 9),
                                                                                ('Karaage', 'Japanese fried chicken with ponzu mayo', 8.00, true, 9),
                                                                                ('Extra Chashu', 'Three slices of braised pork belly', 4.00, true, 9);

-- 10: Taqueria Los Amigos
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Al Pastor Burrito', 'Spit-roasted pork with pineapple, rice, beans', 10.00, true, 10),
                                                                                ('Fish Tacos', 'Battered cod, cabbage slaw, chipotle crema', 11.50, true, 10),
                                                                                ('Carnitas Plate', 'Slow-cooked pork, rice, beans, tortillas, salsa', 13.00, true, 10),
                                                                                ('Chile Relleno', 'Stuffed poblano with cheese, ranchero sauce', 12.00, true, 10),
                                                                                ('Nachos Supreme', 'Chips, beans, cheese, jalapeños, sour cream, guac', 9.50, true, 10),
                                                                                ('Churros', 'Fried dough with cinnamon sugar and chocolate sauce', 5.00, true, 10),
                                                                                ('Mexican Coke', 'Glass bottle, made with real sugar', 3.00, true, 10);

-- 11: Asha Tea House
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Jade Oolong Milk Tea', 'Premium oolong with fresh milk and boba', 6.25, true, 11),
                                                                                ('Jasmine Green Milk Tea', 'Fragrant jasmine green tea with milk', 5.75, true, 11),
                                                                                ('Peach Oolong', 'Cold-brewed oolong with real peach puree', 6.00, true, 11),
                                                                                ('Lavender Latte', 'Espresso with house-made lavender syrup', 5.50, true, 11),
                                                                                ('Hojicha Latte', 'Roasted Japanese green tea latte', 6.00, true, 11),
                                                                                ('Mochi Donut', 'Chewy rice flour donut, assorted glazes', 3.50, true, 11);

-- 12: Beijing Express
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Beijing Beef', 'Crispy beef strips in sweet tangy sauce', 12.50, true, 12),
                                                                                ('Orange Chicken', 'Crispy chicken in orange glaze sauce', 11.50, true, 12),
                                                                                ('Beef Noodle Soup', 'Braised beef, hand-pulled noodles, bok choy', 13.00, true, 12),
                                                                                ('Scallion Pancakes', 'Pan-fried savory pancakes with dipping sauce', 5.50, true, 12),
                                                                                ('General Tso Chicken', 'Crispy chicken in spicy sweet sauce', 11.50, true, 12),
                                                                                ('Fried Dumplings (8pc)', 'Pork and chive dumplings, pan-fried', 8.00, true, 12),
                                                                                ('Egg Drop Soup', 'Silky egg ribbons in seasoned chicken broth', 4.50, true, 12);

-- 13: Curry House
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Chicken Tikka Masala', 'Tandoori chicken in creamy tomato sauce', 14.50, true, 13),
                                                                                ('Butter Chicken', 'Tender chicken in rich buttery tomato gravy', 14.50, true, 13),
                                                                                ('Palak Paneer', 'Spinach curry with house-made paneer cheese', 12.50, true, 13),
                                                                                ('Lamb Biryani', 'Basmati rice layered with spiced lamb', 15.50, true, 13),
                                                                                ('Garlic Naan', 'Tandoor-baked bread with roasted garlic', 3.50, true, 13),
                                                                                ('Samosa (2pc)', 'Crispy pastry filled with spiced potatoes and peas', 5.00, true, 13),
                                                                                ('Mango Lassi', 'Creamy yogurt drink with Alphonso mango', 4.50, true, 13),
                                                                                ('Chana Masala', 'Chickpeas in spiced tomato onion gravy', 11.50, true, 13);

-- 14: Thai Basil
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Pad See Ew', 'Wide rice noodles with Chinese broccoli, egg', 12.50, true, 14),
                                                                                ('Massaman Curry', 'Rich coconut curry with potatoes and peanuts', 14.00, true, 14),
                                                                                ('Chicken Satay', 'Grilled skewers with peanut dipping sauce', 9.50, true, 14),
                                                                                ('Larb Gai', 'Spicy ground chicken salad with mint and lime', 11.00, true, 14),
                                                                                ('Drunken Noodles', 'Spicy stir-fried wide noodles with basil', 13.00, true, 14),
                                                                                ('Coconut Soup', 'Tom Kha with mushrooms, galangal, lemongrass', 8.50, true, 14),
                                                                                ('Fried Banana', 'Crispy battered banana with honey drizzle', 5.50, true, 14);

-- 15: Mediterranean Grill
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Chicken Shawarma Plate', 'Spit-roasted chicken, hummus, rice, salad', 14.00, true, 15),
                                                                                ('Lamb Kebab Plate', 'Grilled lamb skewers with rice and tzatziki', 15.50, true, 15),
                                                                                ('Falafel Wrap', 'Crispy falafel, tahini, pickles in warm pita', 10.00, true, 15),
                                                                                ('Hummus & Pita', 'House-made hummus with warm pita bread', 6.50, true, 15),
                                                                                ('Fattoush Salad', 'Mixed greens, crispy pita, sumac dressing', 8.50, true, 15),
                                                                                ('Baklava', 'Layers of phyllo, walnuts, honey syrup', 4.50, true, 15),
                                                                                ('Lentil Soup', 'Red lentil soup with cumin and lemon', 5.50, true, 15);

-- 16: Top Dog
INSERT INTO menu_items (name, description, price, available, restaurant_id) VALUES
                                                                                ('Hot Dog', 'All beef frank on a steamed bun', 4.25, true, 16),
                                                                                ('Hot Link', 'Spicy smoked sausage on a bun', 4.75, true, 16),
                                                                                ('Bratwurst', 'German-style pork sausage with mustard', 5.25, true, 16),
                                                                                ('Polish Sausage', 'Smoked kielbasa with sauerkraut', 5.00, true, 16),
                                                                                ('Italian Sausage', 'Sweet Italian sausage with peppers', 5.25, true, 16),
                                                                                ('Veggie Dog', 'Plant-based sausage on a steamed bun', 4.75, true, 16);

-- ========== REVIEWS ==========

INSERT INTO reviews (user_id, restaurant_id, rating, comment, created_at) VALUES
                                                                              (1, 1, 5, 'Best burritos near campus, been coming here since freshman year', '2022-07-15 12:30:00'),
                                                                              (1, 2, 4, 'Always solid, wish they had more than one topping though', '2022-07-18 19:00:00'),
                                                                              (1, 3, 5, 'Pad thai is incredible, mango sticky rice is a must', '2022-07-20 18:30:00'),
                                                                              (1, 5, 4, 'Brown sugar boba here is top tier', '2022-07-22 15:00:00'),
                                                                              (1, 6, 5, 'Korean fried chicken is addictive, always get extra sauce', '2022-07-24 20:00:00'),
                                                                              (1, 9, 5, 'Best ramen in Berkeley, no question. The tonkotsu is perfect', '2022-07-28 19:30:00'),
                                                                              (2, 1, 4, 'Super burrito is huge, great value for the price', '2022-07-16 13:00:00'),
                                                                              (2, 3, 5, 'My go-to for Thai food, green curry is perfect', '2022-07-22 19:15:00'),
                                                                              (2, 4, 4, 'Tonkotsu ramen is legit, would come back for sure', '2022-07-25 20:00:00'),
                                                                              (2, 7, 5, 'The mapo tofu is legit spicy, love the Sichuan peppercorn', '2022-07-26 18:45:00'),
                                                                              (2, 13, 5, 'Butter chicken and garlic naan combo is unbeatable', '2022-07-30 19:00:00'),
                                                                              (2, 16, 4, 'Simple but perfect late night food, the bratwurst is the move', '2022-08-01 23:15:00');
