
-- =========================================================
-- Dummy INSERT into the table
-- =========================================================

-- Insert customer with email only
INSERT INTO customer_details (customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('alice@example.com', NULL, 'EMAIL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer with phone only
INSERT INTO customer_details (customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES (NULL, '0212345678', 'PHONE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer with both email and phone
INSERT INTO customer_details (customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('bob@example.com', '0279876543', 'PHONE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert another email-only customer
INSERT INTO customer_details (customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('charlie@example.com', NULL, 'EMAIL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert another phone-only customer
INSERT INTO customer_details (customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES (NULL, '0298765432', 'PHONE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =========================================================
-- Dummy inserts into ORDER_ITEM (Catalog)
-- =========================================================
INSERT INTO order_item (item_description, current_price, status, time_created, time_updated)
VALUES ('iPhone 18', 1299.00, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, status, time_created, time_updated)
VALUES ('Samsung Galaxy S35', 1159.00, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, status, time_created, time_updated)
VALUES ('MacBook Pro 16"', 2999.00, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, status, time_created, time_updated)
VALUES ('Dell XPS 13', 1999.00, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, status, time_created, time_updated)
VALUES ('Google Pixel 12', 899.00, 'DISCONTINUED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, status, time_created, time_updated)
VALUES ('Sony WH-1000XM5 Headphones', 549.00, 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
