Car Dealer Project
==================

Production-ready microservices demo for a car dealer platform. The system is split into independent Spring Boot services with service discovery and Postgres databases, fully runnable via Docker Compose.

Contents
- Overview
- Architecture
- Services
- Local Development
- Running with Docker
- Postman Testing
- Database Access (pgAdmin4)
- Project Structure
- Common Commands

Overview
The platform consists of:
- Eureka Service: Service discovery (Eureka Server).
- Inventory Service: Manage vehicles and dealer inventory, tenant-aware, JWT-protected.
- Payment Service: Process and track payments, integrates with inventory via Feign, tenant-aware, JWT-protected.
- Postgres Databases: One DB per service (inventory-db, payment-db).
- pgAdmin4: Browser UI to inspect databases.

Architecture
- Spring Boot 3.x, Java 21+/Amazon Corretto runtime images.
- Eureka (Spring Cloud Netflix) for service registry.
- OpenFeign for service-to-service call (payment -> inventory).
- PostgreSQL for persistence with Flyway-like auto DDL (hibernate ddl-auto=update).
- JWT authentication using application secrets.
- Containerized with Docker; orchestrated via docker-compose.

Services
1) eureka-service
   - Port: 8761
   - Purpose: Eureka service registry (dashboard enabled)
   - Not exposed to public APIs except the dashboard

2) inventory-service
   - Port: 8081
   - Endpoints (examples):
     - POST /vehicles
     - GET /vehicles/{id}
     - GET /vehicles (filter, paging)
     - Admin sample: GET /admin/dealers/countBySubscription
   - Requires headers:
     - Authorization: Bearer <JWT>
     - X-Tenant-Id: <tenant-id>
   - DB: inventory-db (Postgres)

3) payment-service
   - Port: 8082
   - Endpoints (examples):
     - POST /api/payment/initiate
     - GET /api/payment/{id}
   - Requires headers:
     - Authorization: Bearer <JWT>
     - X-Tenant-Id: <tenant-id>
     - Idempotency-Key: <unique-value> (optional)
   - DB: payment-db (Postgres)
   - Integrates with inventory-service via Feign and Eureka

Local Development
Prerequisites:
- Java 21+ (build uses Maven Wrapper)
- Docker and Docker Compose

Build jars locally (optional; compose will copy from target/):
```bash
cd eureka-service && ./mvnw -DskipTests package
cd ../inventory-service && ./mvnw -DskipTests package
cd ../payment-service && ./mvnw -DskipTests package
```

Running with Docker
From the project root:
```bash
docker compose up -d
```
Services will come up in ~10–20 seconds. Check status:
```bash
docker compose ps
```
Stop the stack:
```bash
docker compose down
```
Rebuild after code changes (service-specific):
```bash
docker compose build inventory-service
docker compose up -d inventory-service
```

Service URLs
- Eureka: http://localhost:8761
- Inventory API: http://localhost:8081
- Payment API: http://localhost:8082
- pgAdmin4: http://localhost:5050

Environment & Discovery
- Services use container hostnames inside the Docker network:
  - inventory-service connects to inventory-db:5432
  - payment-service connects to payment-db:5432
  - both register to Eureka at eureka-service:8761
- Compose sets SPRING_DATASOURCE_URL and Eureka URLs via environment variables to ensure correct connectivity in containers.

Postman Testing
Collections and environments are provided:
- inventory-service/Inventory-Service.postman_collection.json
- inventory-service/Inventory-Service.postman_environment.json
- payment-service/Payment-Service.postman_collection.json
- payment-service/Payment-Service.postman_environment.json

Generate JWT tokens for testing:
```bash
bash inventory-service/generate-tokens.sh
```
Copy the printed values into your Postman environment:
- jwt_token
- admin_jwt_token

Required headers for most requests:
- Authorization: Bearer {{jwt_token}}
- X-Tenant-Id: tenant-a

Example requests:
- Inventory (create vehicle)
  - POST http://localhost:8081/vehicles
  - Body:
    ```json
    {
      "dealerId": "11111111-1111-1111-1111-111111111111",
      "model": "Toyota Camry",
      "price": 25000,
      "status": "AVAILABLE"
    }
    ```
- Payment (initiate)
  - POST http://localhost:8082/api/payment/initiate
  - Headers: Idempotency-Key: 123e4567-e89b-12d3-a456-426614174000
  - Body:
    ```json
    {
      "dealerId": "11111111-1111-1111-1111-111111111111",
      "amount": 99.99,
      "method": "CARD"
    }
    ```

Database Access (pgAdmin4)
Login:
- URL: http://localhost:5050
- Email: admin@example.com
- Password: admin123

Add servers:
1) inventory-db
   - Host: inventory-db
   - Port: 5432
   - Maintenance DB: inventory_db
   - Username: postgres
   - Password: 123
2) payment-db
   - Host: payment-db
   - Port: 5432
   - Maintenance DB: payment_db
   - Username: postgres
   - Password: 123

Project Structure
```
Car-Dealer-Project/
├─ docker-compose.yml
├─ eureka-service/
│  ├─ Dockerfile
│  ├─ pom.xml
│  └─ src/...
├─ inventory-service/
│  ├─ Dockerfile
│  ├─ pom.xml
│  ├─ generate-tokens.sh
│  └─ src/...
└─ payment-service/
   ├─ Dockerfile
   ├─ pom.xml
   └─ src/...
```

Common Commands
```bash
# Start/stop
docker compose up -d
docker compose down

# Status & logs
docker compose ps
docker logs -f inventory-service
docker logs -f payment-service
docker logs -f eureka-service
docker logs -f pgadmin

# Rebuild specific service
docker compose build inventory-service
docker compose up -d inventory-service
```

Notes
- On first start, pgAdmin may take a few seconds to initialize; refresh the page if needed.
- If you want to use a desktop pgAdmin instead of the container, expose DB ports in compose (or connect via the Docker network using the containerized pgAdmin).


