# SmartCourierSystem Execution Guide

This document provides complete, step-by-step instructions for starting, testing, and managing the SmartCourierSystem microservices.

---

## 1. Start the Application (Docker Setup)
1. Open terminal in the project root folder.
2. Run the following command:
   ```bash
   docker-compose up --build
   ```
   **This will start:**
   * MariaDB (MySQL)
   * RabbitMQ
   * Eureka Server
   * API Gateway
   * All Microservices (Auth, Delivery, Tracking, Admin)

---

## 2. Verify Eureka Server (Service Registry)
1. Open your browser and go to: `http://localhost:8761`
2. Check that the following services are registered:
   * AUTH-SERVICE
   * DELIVERY-SERVICE
   * TRACKING-SERVICE
   * ADMIN-SERVICE
   * API-GATEWAY
   *Note: If services are not visible, there might be a Eureka registration issue.*

---

## 3. Register User (Auth Service)
*   **Endpoint**: `POST http://localhost:8081/api/auth/register`
*   **Body (JSON)**:
    ```json
    {
      "username": "user123",
      "password": "password",
      "email": "user@example.com",
      "role": "USER"
    }
    ```
*   **Business Logic**: Password is encrypted using BCrypt and the user is saved in the database.

---

## 4. Login User
*   **Endpoint**: `POST http://localhost:8081/api/auth/login`
*   **Body (JSON)**:
    ```json
    {
      "username": "user123",
      "password": "password"
    }
    ```
*   **Output**: JWT Token (Use this token for secured APIs).

---

## 5. Create Delivery
*   **Endpoint**: `POST http://localhost:8082/api/deliveries`
*   **Internal Actions**:
    * Delivery is saved in the database.
    * Relationships (parcel, address) are set.
    * An event is sent to RabbitMQ (Status: CREATED).

---

## 6. RabbitMQ Processing (Async Flow)
RabbitMQ receives the event and routes it using:
*   **Exchange**: `tracking.exchange`
*   **Queue**: `tracking.queue`
*   **Routing Key**: `tracking.routingKey`
*   *This decouples services, meaning no direct API call is needed between Delivery and Tracking.*

---

## 7. Tracking Service (Consumer)
The Tracking Service automatically listens to the queue. When an event is received, a new tracking record is created in the database.

---

## 8. Get Tracking Details
*   **Endpoint**: `GET http://localhost:8083/api/tracking/{trackingNumber}`
*   **Returns**: Full tracking history for the parcel.

---

## 9. Admin Operations
*   **View all deliveries**: `GET http://localhost:8084/api/admin/deliveries`
*   **Update delivery**: `PUT http://localhost:8084/api/admin/delivery/{id}`
    *   **Body (JSON)**:
        ```json
        { "status": "DELIVERED" }
        ```
*   **Business Logic**: Admin acts as an orchestrator and calls the delivery-service internally.

---

## 10. API Gateway Usage
Instead of calling services directly, use the Gateway (Port 8090):
*   `http://localhost:8090/auth/**`
*   `http://localhost:8090/delivery/**`
*   `http://localhost:8090/tracking/**`
*   *Benefits: Single entry point and automatic routing.*

---

## 11. Swagger Testing
Open Swagger UI for easy testing:
*   Auth: `http://localhost:8081/swagger-ui.html`
*   Delivery: `http://localhost:8082/swagger-ui.html`
*   Tracking: `http://localhost:8083/swagger-ui.html`

---

## 12. Database Verification (MariaDB)
*   **Port**: 3307
*   Check the tables: `user`, `delivery`, `tracking`.
*   *Each service has its own database following microservice design principles.*

---

## 13. RabbitMQ Dashboard
*   **URL**: `http://localhost:15672`
*   **Login**: `guest` / `guest`
*   *Check Queue messages, Exchanges, and Consumers.*

---

## 14. Logs Monitoring
Use Docker logs for debugging:
*   `docker logs delivery-service`
*   `docker logs tracking-service`

---

## 15. Stop Application
Run the following command:
```bash
docker-compose down
```

---

## Full Flow Summary
1. User registers & logs in -> gets JWT.
2. Delivery created -> event sent to RabbitMQ.
3. Tracking service consumes event.
4. Tracking history created automatically.
5. Admin manages deliveries.

---

## Key Concepts Used
* Microservices Architecture
* Event-driven communication (RabbitMQ)
* Service Discovery (Eureka)
* API Gateway
* JWT Security
* Docker Containerization
