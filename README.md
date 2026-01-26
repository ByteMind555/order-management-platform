# 🛒 e-Kart - Order Management Platform

> A modern, event-driven order management system built for scalability and real-time communication

## 📋 Overview

The **e-Kart Order Management Platform** is a comprehensive solution designed to streamline order creation, tracking, and updates. Built with modern microservices architecture, it leverages Apache Kafka for reliable event streaming and provides seamless multi-channel notifications to keep customers informed on updates.


## 📝 API Summary
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/orders` | Create a new order. Accepts a JSON payload with `customerId`, `items`, and optional `totalValue`. Returns the created order with status `201`. |
| GET    | `/orders` | Search orders with optional filtering and pagination. Query parameters: `status` (CREATED, COMPLETED, CANCELLED), `page` (default 0), `size` (default 20). Returns paginated list of orders. |
| GET    | `/orders/{orderId}` | Retrieve a specific order by its ID. Returns order details or `404` if not found. |
| PATCH  | `/orders/{orderId}` | Update the status of an existing order. Accepts a JSON payload with new `status`. Returns updated order or errors (`400` for invalid transition, `404` if not found). |

---

## Technology Stack

| Component | Technology                                                             |
|-----------|------------------------------------------------------------------------|
| API Framework | Spring Boot / REST API                                                 |
 | Security| Spring security - Auth - <br/>Bearer token 'order-management-platform' | 
| Database | H2 Database                                                            |
| Message Queue | Apache Kafka  <br/> Start Kafka <br/> ./bin/kafka-server-start.sh config/server.properties                                 |
| Polling Mechanism | Task Scheduler                                                         |
| Notification Service | Microservice Architecture                                              |
| Async Processing | Spring Async / Scheduler                                               |

---

## 🏗️ Architecture and System Design

### 📡 API documentation:
![swagger.png](order-contracts/images/swagger.png)

### Application:
![architecture.png](order-contracts/images/architecture.png)

---

## Create and Update:
![create_update_flow.png](order-contracts/images/create_update_flow.png)

## Get and Search:
![get_search.png](order-contracts/images/get_search.png)

---
## DB:
![db.png](order-contracts/images/db.png)
http://localhost:8080/h2-console/
---

### Step-by-Step Process

| Step | Component | Action                                                    |
|------|-----------|-----------------------------------------------------------|
| 1 | Order Controller | Receive POST, GET and PATCH request to `/api/v1/orders`   |
| 2 | H2 DB | Persist new order or order state changes                  |
| 3 | orderEvent Scheduler | Poll database every 5 seconds for state changes           |
| 4 | Kafka Topic | Push create/update state change events                    |
| 5 | Event Listener | Listen and consume events from `order-notification-topic` |
| 6 | Notification Service | Process and route notifications                           |
| 7 | Multi-channel | Send Email and SMS notifications to users                 |

---

### Order Creation Flow

1. **Initiation**: An order is initiated through the front-end interface.
2. **Kafka Messaging**: The order details are sent to the Kafka messaging queue for processing.
3. **Processing Service**: A dedicated service listens to the Kafka queue, processes the order, and updates the order status accordingly.

### Order Update Flow

1. **Order Update**: Updates to existing orders can be triggered either from the front-end or the processing service as needed.
2. **Messaging**: Similar to order creation, updates are communicated through Kafka.
3. **Notification**: Multi-channel notifications are sent out to stakeholders to inform them of changes in the order status.

### Get an Order Flow

1. **GET Order**: Get an order by its ID.
2. **Lookup**: The Order is looked-up in the H2 database table `customer_order`.
3. **Parameters**: `orderId`: The ID of the order you want to retrieve.

### Searching Orders Flow

1. **Search Order**: Search for orders based on their status with pagination. 
2. **Lookup**: The Order is looked-up in the H2 database table `customer_order`.
4. **Parameters:**
- `status`: The status of the orders to be searched.
- `page`: The page number for pagination.
- `size`: The number of orders to return per page.

---


## Technical Details:
### GET Order by ID
```
GET /api/v1/order/{orderId}
```

- **Description:** Retrieve a specific order by its ID
- **Parameters:**
    - `orderId` (path): The ID of the order to retrieve

**Response:**
```json
{
  "orderId": "string",
  "customerId": "string",
  "items": [
    {
      "productId": "string",
      "quantity": "integer",
      "price": "number"
    }
  ],
  "totalAmount": "number",
  "status": "string",
  "createdAt": "ISO-8601 timestamp"
}
```

### Search Orders with Filters & Pagination
```
GET /api/v1/order?status={status}&page={page}&size={size}
```

- **Description:** Search for orders based on status with pagination support
- **Parameters:**
    - `status` (query): Filter orders by status (e.g., PENDING, COMPLETED, CANCELLED)
    - `page` (query): The page number for pagination (default: 0)
    - `size` (query): Number of orders per page (default: 10)

**Response:**
```json
{
  "content": [
    {
      "orderId": "string",
      "customerId": "string",
      "status": "string",
      "totalAmount": "number",
      "createdAt": "ISO-8601 timestamp"
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 100,
  "totalPages": 10
}
```

---

## 📊 Kafka Topics

### order-notification-topic

**Purpose:** Carries order creation and update events
```
kafka.topic.order-notification=order-notification-topic
spring.kafka.consumer.group-id=order-service-group    
```
**Message Format:**
```json sample
{
  "customerId": 12345,
  "customerName": "John Doe",
  "orderId": 987654321,
  "customerEmail": "john.doe@example.com",
  "customerPhone": "+64-21-123-4567",
  "notificationPreference": "EMAIL",
  "orderStatus": "CREATED",
  "itemDescriptionAndQuantity": {
    "iPhone 15 Pro": 1,
    "USB-C Charger": 2
  },
  "totalValue": 1599.99,
  "currency": "NZD"
}
```

## Conclusion

This platform aims to provide a seamless experience for managing orders with a strong focus on performance and reliability.
