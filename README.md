# 🚚 Delivery Agent Real-Time Location Tracker

A Spring Boot multi-module application powered by **Apache Kafka** for real-time tracking and updating of delivery agent locations.

---

## 🏗️ Architecture

```
Delivery Agent (HTTP POST)
        │
        ▼
┌──────────────────────────────┐
│     kafka-application        │  :8080
│  ┌────────────────────────┐  │
│  │   LocationProducer     │  │
│  └──────────┬─────────────┘  │
│             │ Kafka Topics   │
│  ┌──────────▼─────────────┐  │
│  │   LocationConsumer     │  │
│  │   (persist to H2/DB)   │  │
│  └────────────────────────┘  │
└──────────────────────────────┘
        │ Kafka
        ▼
┌──────────────────────────────┐
│       enduser                │  :8081
│  ┌────────────────────────┐  │
│  │ EndUserLocationConsumer│  │
│  └──────────┬─────────────┘  │
│             │ WebSocket push │
│  ┌──────────▼─────────────┐  │
│  │   TrackingController   │  │
│  │   REST + WS APIs       │  │
│  └────────────────────────┘  │
└──────────────────────────────┘
```

---

## 📦 Modules

| Module | Port | Responsibility |
|--------|------|----------------|
| `kafka_application` | 8080 | Ingests location events, produces to Kafka, persists history |
| `enduser` | 8081 | Consumes from Kafka, serves REST & WebSocket APIs to end users |

---

## 🚀 Quick Start

### 1. Start Kafka (Docker)

```bash
docker-compose up -d
```

Kafka UI is available at **http://localhost:9090**

### 2. Build

```bash
mvn clean install
```

### 3. Run kafka_application

```bash
cd kafka_application
mvn spring-boot:run
```

### 4. Run enduser

```bash
cd enduser
mvn spring-boot:run
```

---

## 🔌 API Reference

### kafka_application (port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/delivery/location` | Publish agent location update |
| `GET`  | `/api/delivery/{agentId}/history` | Get full history for an agent |
| `GET`  | `/api/delivery/order/{orderId}/location` | Latest location for an order |
| `GET`  | `/api/delivery/order/{orderId}/route` | Full route for an order |
| `GET`  | `/api/delivery/agents/locations` | Latest location for all agents |

### enduser (port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET`  | `/api/delivery/{orderId}/location` | Latest location for an order |
| `GET`  | `/api/delivery/{orderId}/eta` | Estimated time of arrival |
| `GET`  | `/api/delivery/agent/{agentId}/history` | Agent location history |
| `GET`  | `/api/delivery/active` | All active deliveries |
| `WS`   | `/ws/delivery` → `/topic/tracking/{orderId}` | Real-time location stream |
| `WS`   | `/ws/delivery` → `/topic/notifications/{orderId}` | Delivery notifications |

---

## 📡 Sample Requests

### Publish a location update
```bash
curl -X POST http://localhost:8080/api/delivery/location \
  -H "Content-Type: application/json" \
  -d '{
    "deliveryAgentId": "agent-001",
    "orderId": "order-100",
    "latitude": 28.7041,
    "longitude": 77.1025,
    "status": "IN_TRANSIT"
  }'
```

### Get current location
```bash
curl http://localhost:8081/api/delivery/order-100/location
```

### Get ETA
```bash
curl http://localhost:8081/api/delivery/order-100/eta
```

---

## 📨 Kafka Topics

| Topic | Partitions | Purpose |
|-------|-----------|---------|
| `delivery-location` | 3 | Real-time agent location events |
| `delivery-notifications` | 2 | Delivery status notifications |
| `location-analytics` | 1 | Analytics & reporting stream |

---

## 🛠 Tech Stack

- **Java 17**
- **Spring Boot 3.2**
- **Spring Kafka**
- **Spring WebSocket (STOMP)**
- **Apache Kafka 7.5**
- **H2** (dev) / **MySQL** (prod)
- **Lombok**
- **Maven**
- **Docker Compose**

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 🗄️ H2 Console (dev)

Access at: http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:deliverydb`  
Username: `sa` | Password: *(empty)*

---

## ⚙️ Switch to MySQL (Production)

In `kafka_application/src/main/resources/application.properties`, comment out the H2 block and uncomment:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/delivery_db
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

And add MySQL dependency to `kafka_application/pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```
