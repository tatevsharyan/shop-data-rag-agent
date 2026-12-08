-- Builds data/olist.db from the Olist CSV files in data/raw/.
-- Run with: scripts/build_db.sh

PRAGMA foreign_keys = OFF;

-- 1. Staging tables: raw CSV text, loaded as-is.
CREATE TEMP TABLE s_customers(customer_id, customer_unique_id, zip, city, state);
CREATE TEMP TABLE s_sellers(seller_id, zip, city, state);
CREATE TEMP TABLE s_products(product_id, category, name_len, desc_len, photos, weight, length, height, width);
CREATE TEMP TABLE s_categories(category_pt, category_en);
CREATE TEMP TABLE s_orders(order_id, customer_id, status, purchased, approved, carrier, delivered, estimated);
CREATE TEMP TABLE s_items(order_id, item_no, product_id, seller_id, shipping_limit, price, freight);
CREATE TEMP TABLE s_payments(order_id, seq, type, installments, value);
CREATE TEMP TABLE s_reviews(review_id, order_id, score, title, message, created, answered);

.import --csv --skip 1 data/raw/olist_customers_dataset.csv s_customers
.import --csv --skip 1 data/raw/olist_sellers_dataset.csv s_sellers
.import --csv --skip 1 data/raw/olist_products_dataset.csv s_products
.import --csv --skip 1 data/raw/product_category_name_translation.csv s_categories
.import --csv --skip 1 data/raw/olist_orders_dataset.csv s_orders
.import --csv --skip 1 data/raw/olist_order_items_dataset.csv s_items
.import --csv --skip 1 data/raw/olist_order_payments_dataset.csv s_payments
.import --csv --skip 1 data/raw/olist_order_reviews_dataset.csv s_reviews

-- 2. Final tables: clear names, real types, empty strings become NULL.
CREATE TABLE customers (
    customer_id        TEXT PRIMARY KEY,  -- one id per order
    customer_unique_id TEXT NOT NULL,     -- the same person across orders
    zip_code_prefix    TEXT,
    city               TEXT,
    state              TEXT               -- Brazilian state code, e.g. SP
);

CREATE TABLE sellers (
    seller_id       TEXT PRIMARY KEY,
    zip_code_prefix TEXT,
    city            TEXT,
    state           TEXT
);

CREATE TABLE products (
    product_id         TEXT PRIMARY KEY,
    category           TEXT,              -- English category name
    category_pt        TEXT,              -- original Portuguese category name
    name_length        INTEGER,
    description_length INTEGER,
    photos_qty         INTEGER,
    weight_g           REAL,
    length_cm          REAL,
    height_cm          REAL,
    width_cm           REAL
);

CREATE TABLE orders (
    order_id              TEXT PRIMARY KEY,
    customer_id           TEXT NOT NULL REFERENCES customers(customer_id),
    status                TEXT NOT NULL,  -- delivered, shipped, canceled, ...
    purchased_at          TEXT NOT NULL,  -- 'YYYY-MM-DD HH:MM:SS'
    approved_at           TEXT,
    shipped_at            TEXT,           -- handed to the carrier
    delivered_at          TEXT,           -- received by the customer
    estimated_delivery_at TEXT            -- a date only: time is always 00:00:00
);

CREATE TABLE order_items (
    order_id          TEXT NOT NULL REFERENCES orders(order_id),
    item_number       INTEGER NOT NULL,
    product_id        TEXT NOT NULL REFERENCES products(product_id),
    seller_id         TEXT NOT NULL REFERENCES sellers(seller_id),
    shipping_limit_at TEXT,
    price             REAL NOT NULL,      -- in BRL
    freight_value     REAL NOT NULL,      -- in BRL
    PRIMARY KEY (order_id, item_number)
);

CREATE TABLE payments (
    order_id     TEXT NOT NULL REFERENCES orders(order_id),
    sequence     INTEGER NOT NULL,
    type         TEXT,                    -- credit_card, boleto, voucher, debit_card
    installments INTEGER,
    value        REAL,                    -- in BRL
    PRIMARY KEY (order_id, sequence)
);

CREATE TABLE reviews (
    review_id   TEXT NOT NULL,
    order_id    TEXT NOT NULL REFERENCES orders(order_id),
    score       INTEGER NOT NULL,         -- 1 to 5
    title       TEXT,                     -- Portuguese, often empty
    message     TEXT,                     -- Portuguese, often empty
    created_at  TEXT,
    answered_at TEXT,
    PRIMARY KEY (review_id, order_id)
);

INSERT INTO customers SELECT customer_id, customer_unique_id, NULLIF(zip,''), NULLIF(city,''), NULLIF(state,'') FROM s_customers;
INSERT INTO sellers   SELECT seller_id, NULLIF(zip,''), NULLIF(city,''), NULLIF(state,'') FROM s_sellers;
INSERT INTO products
SELECT p.product_id, COALESCE(c.category_en, NULLIF(p.category,'')), NULLIF(p.category,''),
       CAST(NULLIF(p.name_len,'') AS INTEGER), CAST(NULLIF(p.desc_len,'') AS INTEGER),
       CAST(NULLIF(p.photos,'') AS INTEGER),   CAST(NULLIF(p.weight,'') AS REAL),
       CAST(NULLIF(p.length,'') AS REAL), CAST(NULLIF(p.height,'') AS REAL), CAST(NULLIF(p.width,'') AS REAL)
FROM s_products p LEFT JOIN s_categories c ON c.category_pt = p.category;
INSERT INTO orders
SELECT order_id, customer_id, status, purchased, NULLIF(approved,''), NULLIF(carrier,''),
       NULLIF(delivered,''), NULLIF(estimated,'')
FROM s_orders;
INSERT INTO order_items
SELECT order_id, CAST(item_no AS INTEGER), product_id, seller_id, NULLIF(shipping_limit,''),
       CAST(price AS REAL), CAST(freight AS REAL)
FROM s_items;
INSERT INTO payments
SELECT order_id, CAST(seq AS INTEGER), NULLIF(type,''), CAST(NULLIF(installments,'') AS INTEGER), CAST(value AS REAL)
FROM s_payments;
INSERT OR IGNORE INTO reviews
SELECT review_id, order_id, CAST(score AS INTEGER), NULLIF(TRIM(title),''), NULLIF(TRIM(message),''),
       NULLIF(created,''), NULLIF(answered,'')
FROM s_reviews;

-- 3. Indexes for common joins and filters.
CREATE INDEX idx_orders_customer    ON orders(customer_id);
CREATE INDEX idx_orders_purchased   ON orders(purchased_at);
CREATE INDEX idx_items_product      ON order_items(product_id);
CREATE INDEX idx_items_seller       ON order_items(seller_id);
CREATE INDEX idx_reviews_order      ON reviews(order_id);
CREATE INDEX idx_products_category  ON products(category);
CREATE INDEX idx_customers_unique   ON customers(customer_unique_id);

ANALYZE;
VACUUM;
