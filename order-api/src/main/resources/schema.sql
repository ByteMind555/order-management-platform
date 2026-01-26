-- =========================================================
-- CUSTOMER_DETAILS
-- =========================================================
CREATE TABLE customer_details (
    customer_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name      VARCHAR(255),
    customer_email     VARCHAR(255),
    customer_phone     VARCHAR(20),
    notification_preference     VARCHAR(20),
    time_created       TIMESTAMP NOT NULL,
    time_updated       TIMESTAMP NOT NULL,
    CONSTRAINT chk_customer_contact
        CHECK (customer_email IS NOT NULL OR customer_phone IS NOT NULL),
    CONSTRAINT chk_notification_preference
            CHECK (notification_preference IN ('SMS', 'EMAIL'))
);

CREATE UNIQUE INDEX idx_customer_email
    ON customer_details (customer_email);

CREATE UNIQUE INDEX idx_customer_phone
    ON customer_details (customer_phone);

-- =========================================================
-- ORDER_ITEM (Catalog)
-- =========================================================
CREATE TABLE order_item (
    item_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_description VARCHAR(255) NOT NULL,
    current_price    NUMERIC(12,2) NOT NULL,
    currency         VARCHAR(4) NOT NULL,
    status           VARCHAR(20) NOT NULL,
    time_created     TIMESTAMP NOT NULL,
    time_updated     TIMESTAMP NOT NULL,
    CONSTRAINT chk_item_status
        CHECK (status IN ('AVAILABLE', 'DISCONTINUED'))
);

CREATE INDEX idx_order_item_status
    ON order_item (status);

-- =========================================================
-- CUSTOMER_ORDER (Order Header)
-- =========================================================
CREATE TABLE customer_order (
    order_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id    BIGINT NOT NULL,
    total_value    NUMERIC(12,2) NOT NULL,
    currency       VARCHAR(4) NOT NULL,
    status         VARCHAR(20) NOT NULL,
    time_created   TIMESTAMP NOT NULL,
    time_updated   TIMESTAMP NOT NULL,
    CONSTRAINT fk_order_customer
        FOREIGN KEY (customer_id)
        REFERENCES customer_details(customer_id),
    CONSTRAINT chk_order_status
        CHECK (status IN ('CREATED','CANCELLED','COMPLETED'))
);

CREATE INDEX idx_order_customer_id
    ON customer_order (customer_id);

CREATE INDEX idx_order_status
    ON customer_order (status);

CREATE INDEX idx_order_time_created
    ON customer_order (time_created);

-- =========================================================
-- CUSTOMER_ORDER_ITEM (Order Line / Details)
-- =========================================================
CREATE TABLE customer_order_item (
    order_item_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id       BIGINT NOT NULL,
    item_id        BIGINT NOT NULL,
    quantity       INTEGER NOT NULL,
    unit_price     NUMERIC(12,2) NOT NULL,
    total_cost     NUMERIC(12,2) NOT NULL,
    currency       VARCHAR(20) NOT NULL,
    time_created   TIMESTAMP NOT NULL,
    time_updated   TIMESTAMP NOT NULL,
    CONSTRAINT fk_coi_order
        FOREIGN KEY (order_id)
        REFERENCES customer_order(order_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_coi_item
        FOREIGN KEY (item_id)
        REFERENCES order_item(item_id),
    CONSTRAINT chk_quantity_positive
        CHECK (quantity > 0),
    CONSTRAINT chk_total_cost_valid
        CHECK (total_cost = quantity * unit_price)
);

CREATE INDEX idx_coi_order_id
    ON customer_order_item (order_id);

CREATE INDEX idx_coi_item_id
    ON customer_order_item (item_id);

-- =========================================================
-- CUSTOMER_ORDER_EVENT (Notification / Outbox)
-- =========================================================
CREATE TABLE customer_order_event (
    event_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    aggregate_type  VARCHAR(50) NOT NULL,
    aggregate_id    BIGINT NOT NULL,
    event_type      VARCHAR(100) NOT NULL,
    payload         CLOB NOT NULL,
    status          VARCHAR(20) NOT NULL,
    retry_count     INTEGER DEFAULT 0,
    next_retry_at   TIMESTAMP,
    time_created    TIMESTAMP NOT NULL,
    time_updated    TIMESTAMP NOT NULL,
    CONSTRAINT chk_event_status
        CHECK (status IN ('PENDING','PROCESSING','RETRY','SENT','FAILED'))
);

CREATE INDEX idx_order_event_status
    ON customer_order_event (status);

CREATE INDEX idx_order_event_created
    ON customer_order_event (time_created);

CREATE INDEX idx_order_event_retry
    ON customer_order_event (status, next_retry_at);

CREATE INDEX idx_order_event_aggregate
    ON customer_order_event (aggregate_type, aggregate_id);


ALTER TABLE customer_details
    ALTER COLUMN customer_id RESTART WITH 100000;

ALTER TABLE order_item
    ALTER COLUMN item_id RESTART WITH 200001;

ALTER TABLE customer_order
    ALTER COLUMN order_id RESTART WITH 300001;

ALTER TABLE customer_order_item
    ALTER COLUMN order_item_id RESTART WITH 400001;

ALTER TABLE customer_order_event
    ALTER COLUMN event_id RESTART WITH 500001;