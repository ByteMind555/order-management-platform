
# Get/Search Flow Documentation

## Getting an Order
To retrieve a specific order by its ID, you can use the following endpoint:
### GET /api/v1/order/{orderId}

- **Description:** Get an order by its ID.
- **Parameters:**
  - `orderId`: The ID of the order you want to retrieve.

## Searching Orders
To search for orders, you can use the following endpoint:

### GET /api/v1/order?status={status}&page={page}&size={size}

- **Description:** Search for orders based on their status with pagination.
- **Parameters:**
  - `status`: The status of the orders to be searched.
  - `page`: The page number for pagination.
  - `size`: The number of orders to return per page.