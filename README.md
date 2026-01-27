# 🛒 e-Kart - Order Management Platform

> A modern, event-driven order management system built for scalability and real-time communication

## 📋 Overview

The **e-Kart Order Management Platform** is a comprehensive solution designed to streamline order creation, tracking, and updates. Built with modern microservices architecture, it leverages Apache Kafka for reliable event streaming and provides seamless multi-channel notifications to keep customers informed on updates.

Order Management Platform Page: https://bytemind555.github.io/TestWebPage/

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

### Database:
![h2_console.png](order-contracts/images/h2_console.png)
![h2_console_table.png](order-contracts/images/h2_console_table.png)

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

### Event failure and retry

![retryFlow.png](order-contracts/images/output/retryFlow.png)

### Security 
![security.png](order-contracts/images/output/security.png)

### Create Order
```
http://localhost:8080/api/v1/orders
```
- **Description:** Create order by its ID
- **Request Body:**
```aiignore
{
  "customerId": 100003,
  "items": [
    {
      "itemId": 200002,
      "quantity": 1
    },
    {
      "itemId": 200004,
      "quantity": 2
    }
  ]
}

```

- **Response Body:**
```aiignore
{
  "id": 300002,
  "customerId": 100003,
  "items": [
    {
      "itemId": 200002,
      "itemDescription": "Samsung Galaxy S35",
      "quantity": 1,
      "unitPrice": 1159.00,
      "totalCost": 1159.00
    },
    {
      "itemId": 200004,
      "itemDescription": "Dell XPS 13",
      "quantity": 2,
      "unitPrice": 1999.00,
      "totalCost": 3998.00
    }
  ],
  "totalValue": 5157.00,
  "status": "CREATED",
  "createdAt": "2026-01-27T00:20:05.708553",
  "updatedAt": "2026-01-27T00:20:05.708563"
}
```

### Update Orderr
```
http://localhost:8080/api/v1/orders/300001
```
- **Description:** Create order by its ID
- **Request Body:**
```aiignore
{
  "status": "COMPLETED"
}
```

- **Response Body:**
```aiignore
{
  "id": 300001,
  "customerId": 100000,
  "items": [
    {
      "itemId": 200002,
      "itemDescription": "Samsung Galaxy S35",
      "quantity": 1,
      "unitPrice": 1159.00,
      "totalCost": 1159.00
    },
    {
      "itemId": 200004,
      "itemDescription": "Dell XPS 13",
      "quantity": 2,
      "unitPrice": 1999.00,
      "totalCost": 3998.00
    }
  ],
  "totalValue": 5157.00,
  "status": "COMPLETED",
  "createdAt": "2026-01-27T00:19:45.666651",
  "updatedAt": "2026-01-27T00:22:05.372481"
}
```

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
  "id": 300002,
  "customerId": 100003,
  "items": [
    {
      "itemId": 200002,
      "itemDescription": "Samsung Galaxy S35",
      "quantity": 1,
      "unitPrice": 1159.00,
      "totalCost": 1159.00
    },
    {
      "itemId": 200004,
      "itemDescription": "Dell XPS 13",
      "quantity": 2,
      "unitPrice": 1999.00,
      "totalCost": 3998.00
    }
  ],
  "totalValue": 5157.00,
  "status": "CREATED",
  "createdAt": "2026-01-27T00:20:05.708553",
  "updatedAt": "2026-01-27T00:20:05.708563"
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
  "totalElements": 2,
  "totalPages": 1,
  "page": 0,
  "size": 20,
  "orders": [
    {
      "id": 300001,
      "customerId": 100000,
      "items": [
        {
          "itemId": 200002,
          "itemDescription": "Samsung Galaxy S35",
          "quantity": 1,
          "unitPrice": 1159.00,
          "totalCost": 1159.00
        },
        {
          "itemId": 200004,
          "itemDescription": "Dell XPS 13",
          "quantity": 2,
          "unitPrice": 1999.00,
          "totalCost": 3998.00
        }
      ],
      "totalValue": 5157.00,
      "status": "COMPLETED",
      "createdAt": "2026-01-27T00:19:45.666651",
      "updatedAt": "2026-01-27T00:22:05.372481"
    },
    {
      "id": 300002,
      "customerId": 100003,
      "items": [
        {
          "itemId": 200002,
          "itemDescription": "Samsung Galaxy S35",
          "quantity": 1,
          "unitPrice": 1159.00,
          "totalCost": 1159.00
        },
        {
          "itemId": 200004,
          "itemDescription": "Dell XPS 13",
          "quantity": 2,
          "unitPrice": 1999.00,
          "totalCost": 3998.00
        }
      ],
      "totalValue": 5157.00,
      "status": "CANCELLED",
      "createdAt": "2026-01-27T00:20:05.708553",
      "updatedAt": "2026-01-27T00:21:50.677547"
    }
  ]
}
```
---

## Postman collection
[orderManagementService.json](order-contracts/postman/orderManagementService.json)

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
