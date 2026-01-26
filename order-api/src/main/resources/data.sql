
-- =========================================================
-- Dummy INSERT into the table
-- =========================================================

-- Insert customer with email only
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('Tony Stark', 'tony.stark@starkindustries.com', NULL, 'EMAIL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer with email only
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('Jack Sparrow', 'captain.sparrow@blackpearl.sea', NULL, 'EMAIL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer with phone only
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('Chris Nolan', NULL, '+1 212 555 0678', 'SMS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer with both email and phone
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('Ethan Hunt', 'hunt@mi.co.nz', '+1 310 555 0909', 'SMS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert customer with email only
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('Bruce Wayne', 'bruce.wayne@wayneenterprises.com', NULL, 'EMAIL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert another email-only customer
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('Luke Skywalker', 'luke.skywalker@jediorder.org', NULL, 'EMAIL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert another phone-only customer
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('John Wick', NULL, '+1 917 555 7777', 'SMS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert another phone-only customer
INSERT INTO customer_details (customer_name, customer_email, customer_phone, notification_preference, time_created, time_updated)
VALUES ('James Bond', NULL, '+44 7700 900007', 'SMS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =========================================================
-- Dummy inserts into ORDER_ITEM (Catalog)
-- =========================================================
INSERT INTO order_item (item_description, current_price, currency, status, time_created, time_updated)
VALUES ('iPhone 18', 1299.00, 'NZD', 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, currency, status, time_created, time_updated)
VALUES ('Samsung Galaxy S35', 1159.00, 'NZD', 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, currency, status, time_created, time_updated)
VALUES ('MacBook Pro 16"', 2999.00, 'NZD', 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, currency, status, time_created, time_updated)
VALUES ('Dell XPS 13', 1999.00, 'NZD', 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, currency, status, time_created, time_updated)
VALUES ('Google Pixel 12', 899.00, 'NZD', 'DISCONTINUED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO order_item (item_description, current_price, currency, status, time_created, time_updated)
VALUES ('Sony WH-1000XM5 Headphones', 549.00, 'NZD', 'AVAILABLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
