-- existing schema from hibernate auto-ddl
-- all changes after this point go through flyway

CREATE TABLE users
(
    id         BIGSERIAL PRIMARY KEY,
    email      VARCHAR(255)   NOT NULL UNIQUE,
    password   VARCHAR(255)   NOT NULL,
    first_name VARCHAR(255),
    last_name  VARCHAR(255),
    phone      VARCHAR(255),
    address    VARCHAR(255),
    role       VARCHAR(255)   NOT NULL,
    balance    NUMERIC(10, 2) NOT NULL DEFAULT 0
);

CREATE TABLE restaurants
(
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    description  VARCHAR(255),
    address      VARCHAR(255),
    phone_number VARCHAR(255),
    latitude     DOUBLE PRECISION,
    longitude    DOUBLE PRECISION,
    cuisine_type VARCHAR(255),
    owner_id     BIGINT REFERENCES users (id)
);

CREATE TABLE menu_items
(
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255)   NOT NULL,
    description   VARCHAR(255),
    price         NUMERIC(10, 2) NOT NULL,
    img_url       VARCHAR(255),
    available     BOOLEAN        NOT NULL DEFAULT TRUE,
    restaurant_id BIGINT         NOT NULL REFERENCES restaurants (id)
);

CREATE TABLE orders
(
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT         NOT NULL REFERENCES users (id),
    restaurant_id    BIGINT         NOT NULL REFERENCES restaurants (id),
    status           VARCHAR(255)   NOT NULL,
    total_amount     NUMERIC(38, 2) NOT NULL,
    delivery_address VARCHAR(255),
    order_time       TIMESTAMP
);

CREATE TABLE order_items
(
    id           BIGSERIAL PRIMARY KEY,
    order_id     BIGINT         NOT NULL REFERENCES orders (id),
    menu_item_id BIGINT         NOT NULL REFERENCES menu_items (id),
    quantity     INTEGER        NOT NULL,
    price        NUMERIC(10, 2) NOT NULL
);

CREATE TABLE reviews
(
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT  NOT NULL REFERENCES users (id),
    restaurant_id BIGINT  NOT NULL REFERENCES restaurants (id),
    rating        INTEGER NOT NULL,
    comment       TEXT,
    created_at    TIMESTAMP
);

CREATE TABLE user_favorites
(
    user_id       BIGINT NOT NULL REFERENCES users (id),
    restaurant_id BIGINT NOT NULL REFERENCES restaurants (id),
    PRIMARY KEY (user_id, restaurant_id)
);