# NearBite

A full-stack food delivery app for finding restaurants near UC Berkeley. Built with Spring Boot, React, PostgreSQL, and Redis.

![Home Page](screenshots/homepage.png)

## About

I got the idea for NearBite from Bear Maps, a project in CS 61B where we built a map app with routing and tile rendering. I kept thinking about how to turn that geospatial foundation into something people would actually use. After picking up Java and Spring Boot over the summer, I spent a few weeks studying food delivery repos on GitHub and watching tutorial videos to understand how the backend patterns work in practice. NearBite is my take on it: a delivery app built around Berkeley restaurants I actually go to, with real map-based discovery instead of just a list.

Customers can browse restaurants on a map, place orders, and track them in real time. Owners get a dashboard to manage menus, handle orders, and check earnings. The seed data uses real Berkeley spots.

## Tech Stack

- Java 11, Spring Boot 2.6.7
- PostgreSQL 14
- Redis 6.2 (shopping cart)
- React 18.2, React Router 6.3
- Leaflet 1.8 + OpenStreetMap (free, no API key)
- WebSocket with STOMP + SockJS (real-time order updates)
- JWT authentication (Customer and Owner roles)
- CSS Modules
- Docker Compose
## Features

**Customer**
- Browse nearby restaurants on an interactive map with markers and popups
- Search by name and filter by cuisine type
- View menus, ratings, estimated delivery time, and reviews
- Add items to cart (Redis-backed, enforces single-restaurant orders)
- Adjust quantities, place orders, pay with wallet balance
- Top up wallet with preset or custom amounts
- Track order status in real time via WebSocket
- Cancel orders before preparation starts (auto-refund to wallet)
- Save favorite restaurants
- Leave star ratings and written reviews
  **Restaurant Owner**
- Earnings summary (gross revenue, 15% platform fee, net earnings)
- View and manage incoming orders with status updates
- Full menu management: add, edit, delete items, toggle availability
- Orders tab and Menu tab in one dashboard
  ![Restaurant Detail](screenshots/restaurantDetails.png)

## Getting Started

You need Docker, Java 11, and Node 16.

1. Start the database and Redis:
```bash
docker-compose up -d
```

2. Start the Spring Boot backend from your IDE or command line. Hibernate creates the tables on first run.
3. Seed the database:
```bash
docker exec -i nearbite-postgres psql -U postgres -d nearbite < seed.sql
```

4. Start the React frontend:
```bash
cd frontend
npm install
npm start
```

App runs at `http://localhost:3000`, API at `http://localhost:8080`.

## Test Accounts

All passwords are `password123`. New accounts get a $100 welcome bonus.

| Email                | Role | Notes |
|----------------------|------|-------|
| ruihan@berkeley.edu  | Customer | Has reviews and favorites |
| matt@berkeley.edu    | Customer | Has reviews |
| carlos@gordo.com     | Owner | Owns Gordo Taqueria |
| priya@curryhouse.com | Owner | Owns Curry House |

![Cart](screenshots/cart.png)

## What I Learned

**Nearby restaurant query.** I started by computing distances in Java, looping through every restaurant row. It worked, but the approach doesn't scale and it felt wrong to pull all that data into the app just to sort it. I moved the Haversine formula into a native SQL query so PostgreSQL handles the distance math and sorts by it in one pass. When I needed average ratings on the home page, I added an `AVG(rating)` subquery to the same query instead of making a separate call for each restaurant. CS 186 drills this into you: if the database can do the work, let the database do the work.

**Real-time order updates.** Customers see status changes without refreshing because the backend pushes updates over WebSocket. Spring's STOMP support handles the routing. Each customer subscribes to `/topic/orders/{userId}`, and when an owner changes a status on their dashboard, it shows up on the customer's page immediately. On the frontend, the old `stompjs` npm package broke webpack because it tried to import Node's `net` module. Switched to `@stomp/stompjs` and the connection code lives directly in the OrderHistory component's `useEffect`.

**Cart in Redis.** Cart data is temporary. It doesn't need to survive a database migration or participate in complex queries. Redis hashes (`cart:{userId} -> {menuItemId: quantity}`) keep cart operations fast without adding load to PostgreSQL. The trade-off is that a Redis restart wipes active carts, which is fine here. The choice came down to access pattern: carts are read and written frequently but short-lived, which is exactly what in-memory storage is good at. CS 61C's memory hierarchy concept made this decision obvious.

**Order status transitions.** I used a `Map<OrderStatus, Set<OrderStatus>>` inside the enum to define which transitions are valid. `PLACED` can go to `CONFIRMED` or `CANCELLED`, but not directly to `DELIVERED`. The transition check is one method call (`canTransitionTo()`), and testing it is just a loop through all statuses asserting which moves are allowed and which aren't. The pattern is an adjacency list. 61B's graph data structures show up in unexpected places.

**Wallet balance and atomicity.** When a customer places an order, the balance deduction and order creation happen in the same `@Transactional` block. If either fails, both roll back. Cancel refunds work the same way. I didn't want a scenario where the balance is deducted but the order fails to save, or where a cancel succeeds but the refund doesn't. CS 186's ACID coverage made me paranoid about exactly this kind of partial failure.

![Owner Dashboard](screenshots/ownerDashboard.png)

## Running Tests

```bash
# from your IDE: right-click src/test/java -> Run All Tests
# or with Maven:
mvn test
```

Tests cover:
- `DistanceUtilTest` - Haversine math verified with known Berkeley coordinates (Soda Hall to Gordo, SF to LA)
- `OrderStatusTest` - valid transitions, terminal states, skip and backward prevention
- `OrderServiceImplTest` - empty cart rejection, insufficient balance, balance deduction on order placement
## Future Improvements

Things I'd work on next:

- Stripe integration for real payments (the wallet is a stand-in)
- Driver role with live GPS tracking on the map
- Image uploads for menu items and restaurant profiles
- Push notifications for order updates
- One-click reorder from order history
- Better delivery time estimates using restaurant prep time
- Pagination (works fine with 16 restaurants, wouldn't hold up with hundreds)
- CI/CD with GitHub Actions