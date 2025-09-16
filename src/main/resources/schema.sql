-- Drop old tables (be careful in production!)
DROP TABLE IF EXISTS royalty_transactions;
DROP TABLE IF EXISTS outbox_event;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS inventory;

-- =========================
-- INVENTORY TABLE
-- =========================
CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id VARCHAR(255) NOT NULL,
    region VARCHAR(100) NOT NULL,
    available_count INT NOT NULL,
    threshold INT NOT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (book_id, region)
);

-- =========================
-- ORDERS TABLE
-- =========================
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(255) NOT NULL UNIQUE,
    book_id VARCHAR(255) NOT NULL,
    author_id VARCHAR(255) NOT NULL,
    region VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    payment_status VARCHAR(50),
    order_status VARCHAR(50),
    order_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =========================
-- OUTBOX EVENT TABLE
-- =========================
CREATE TABLE outbox_event (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aggregate_id VARCHAR(255) NOT NULL,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload LONGTEXT NOT NULL,
    status VARCHAR(50) NOT NULL,   -- NEW, SENT, FAILED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================
-- ROYALTY TRANSACTIONS TABLE
-- =========================
CREATE TABLE royalty_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(255) NOT NULL,
    book_id VARCHAR(255) NOT NULL,
    author_id VARCHAR(255) NOT NULL,
    region VARCHAR(100) NOT NULL,
    royalty_amount DECIMAL(12,2) NOT NULL,
    total_sale_amount DECIMAL(12,2) NOT NULL,
    order_time TIMESTAMP,
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL,
    version INT DEFAULT 0
);
