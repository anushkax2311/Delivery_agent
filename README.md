# 🚚 Delivery Agent Real-Time Location Tracker

A Spring Boot application powered by Apache Kafka for real-time tracking and updating of delivery agent locations. This system enables seamless communication between delivery agents and end users through an event-driven architecture.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Configuration](#configuration)
- [Usage](#usage)
- [API Endpoints](#api-endpoints)
- [Kafka Topics](#kafka-topics)
- [Technologies Used](#technologies-used)
- [Contributing](#contributing)
- [License](#license)

## 🎯 Overview

This project demonstrates a real-time location tracking system for delivery agents using **Apache Kafka** as the messaging backbone. It's designed to handle high-throughput, low-latency location updates across a distributed system with two main components:

- **Kafka Application**: Producer/Consumer services for managing location streams
- **End User**: Interface for receiving real-time delivery updates

The system ensures reliable message delivery, scalability, and real-time synchronization between delivery agents and end users.

## 🏗️ Architecture

### High-Level Design

```
┌─────────────────────────────────────────────────────────────┐
│                    Delivery Agent                            │
│              (Location Updates Producer)                     │
└────────────────────────┬────────────────────────────────────┘
                         │ HTTP/REST
                         ▼
┌──────────────────────────────────────────────────────────────┐
│                    Kafka Application                          │
│  ┌──────────────────────────────────────────────────────────┐│
│  │ Producer: Ingests Location Updates                       ││
│  └──────────────────────────────────────────────────────────┘│
│                         │                                    │
│                         ▼                                    │
│  ┌──────────────────────────────────────────────────────────┐│
│  │ Apache Kafka Topic: Delivery Location Events             ││
│  │ (Partitions for high throughput)                         ││
│  └──────────────────────────────────────────────────────────┘│
│                         │                                    │
│                         ▼                                    │
│  ┌──────────────────────────────────────────────────────────┐│
│  │ Consumer: Processes & Persists Location Data             ││
│  └──────────────────────────────────────────────────────────┘│
└──────────────────────────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│                      End User Module                          │
│         (Receives Real-Time Delivery Updates)                │
└──────────────────────────────────────────────────────────────┘
```

## 📁 Project Structure

```
Delivery_agent/
├── kafka_application/          # Kafka Producer/Consumer Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # Main application code
│   │   │   │   ├── producer/   # Kafka Producer for location events
│   │   │   │   ├── consumer/   # Kafka Consumer for processing updates
│   │   │   │   ├── model/      # Data models (Delivery, Location, etc.)
│   │   │   │   └── service/    # Business logic layer
│   │   │   └── resources/
│   │   │       └── application.properties  # Kafka & App configuration
│   │   └── test/               # Unit & Integration tests
│   └── pom.xml                 # Maven dependencies
│
├── enduser/                    # End User Interface Module
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # REST controllers & services
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
└── README.md                   # Project documentation
```

## ✨ Features

- ✅ **Real-Time Location Tracking**: Push location updates instantly via Kafka
- ✅ **Event-Driven Architecture**: Decoupled producer-consumer pattern
- ✅ **Scalable**: Handle thousands of delivery agents simultaneously
- ✅ **Reliable Message Delivery**: Kafka ensures no message loss
- ✅ **Low Latency**: Optimized for fast location updates
- ✅ **Consumer Groups**: Multiple consumers can process location updates independently
- ✅ **Data Persistence**: Store location history for analytics
- ✅ **REST API**: Simple HTTP endpoints for integration

## 📦 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 8+** (Java 11 or 17 recommended)
- **Maven 3.6+** or **Gradle 6.0+**
- **Apache Kafka 2.8+**
- **Zookeeper 3.4+** (required by Kafka)
- **Git**

### Optional
- Docker (for containerized Kafka setup)
- MySQL/PostgreSQL (for data persistence)

## 🚀 Installation & Setup

### Step 1: Clone the Repository

```bash
git clone https://github.com/anushkax2311/Delivery_agent.git
cd Delivery_agent
```

### Step 2: Install Apache Kafka

#### Option A: Local Installation

Download Kafka from [Apache Kafka](https://kafka.apache.org/downloads)

```bash
# Extract Kafka
tar -xzf kafka_2.13-3.0.0.tgz
cd kafka_2.13-3.0.0

# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# In another terminal, start Kafka
bin/kafka-server-start.sh config/server.properties
```

#### Option B: Docker (Recommended)

```bash
docker-compose up -d
```

Create a `docker-compose.yml`:

```yaml
version: '3'
services:
  zookeeper:
    image: confluentinc/cp-zookeeper:7.0.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
  
  kafka:
    image: confluentinc/cp-kafka:7.0.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:29092,PLAINTEXT_HOST://localhost:9092
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
```

### Step 3: Create Kafka Topics

```bash
# Create delivery-location topic
bin/kafka-topics.sh --create --topic delivery-location \
  --bootstrap-server localhost:9092 \
  --partitions 3 \
  --replication-factor 1

# Verify topic creation
bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```

### Step 4: Build the Application

```bash
# From the project root directory
mvn clean install

# Or for individual modules
cd kafka_application
mvn clean install

cd ../enduser
mvn clean install
```

### Step 5: Run the Applications

#### Terminal 1: Start Kafka Application

```bash
cd kafka_application
mvn spring-boot:run
# Or
java -jar target/kafka-application.jar
```

#### Terminal 2: Start End User Service

```bash
cd enduser
mvn spring-boot:run
# Or
java -jar target/enduser.jar
```

The services should now be running:
- **Kafka Application**: `http://localhost:8080`
- **End User Service**: `http://localhost:8081`

## ⚙️ Configuration

### Kafka Configuration

Edit `kafka_application/src/main/resources/application.properties`:

```properties
# Kafka Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.group-id=delivery-tracking-group

# Application Configuration
server.port=8080
spring.application.name=kafka-application

# Database (if using persistence)
spring.datasource.url=jdbc:mysql://localhost:3306/delivery_db
spring.datasource.username=root
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
```

### End User Configuration

Edit `enduser/src/main/resources/application.properties`:

```properties
spring.kafka.bootstrap-servers=localhost:9092
server.port=8081
spring.application.name=enduser
```

## 📊 Usage

### Publishing Location Updates

Send a POST request to the Kafka application:

```bash
curl -X POST http://localhost:8080/api/delivery/location \
  -H "Content-Type: application/json" \
  -d '{
    "deliveryAgentId": "agent-001",
    "latitude": 28.7041,
    "longitude": 77.1025,
    "timestamp": 1704067200000
  }'
```

### Subscribing to Location Updates

The End User service subscribes to Kafka topics and provides updates via:

**WebSocket Endpoint** (Real-time):
```
ws://localhost:8081/ws/delivery/tracking/{orderId}
```

**REST Endpoint** (Polling):
```bash
curl http://localhost:8081/api/delivery/{orderId}/location
```

## 🔌 API Endpoints

### Kafka Application (Port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/delivery/location` | Publish delivery agent location |
| GET | `/api/delivery/{agentId}/history` | Get location history for agent |
| GET | `/health` | Health check endpoint |

### End User Service (Port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/delivery/{orderId}/location` | Get current delivery location |
| GET | `/api/delivery/{orderId}/eta` | Get estimated time of arrival |
| WS | `/ws/delivery/tracking/{orderId}` | WebSocket for real-time updates |
| GET | `/health` | Health check endpoint |

## 📨 Kafka Topics

### Primary Topics

| Topic Name | Partitions | Replication Factor | Purpose |
|------------|------------|-------------------|---------|
| `delivery-location` | 3 | 1 | Real-time location updates |
| `delivery-notifications` | 2 | 1 | User notifications |
| `location-analytics` | 1 | 1 | Analytics & reporting |

### Topic Creation Command

```bash
# Create main topic
kafka-topics.sh --create \
  --topic delivery-location \
  --bootstrap-server localhost:9092 \
  --partitions 3 \
  --replication-factor 1
```

## 🛠️ Technologies Used

- **Spring Boot 2.x/3.x**: Application framework
- **Apache Kafka**: Distributed message broker
- **Spring Kafka**: Kafka integration for Spring
- **Maven**: Build automation tool
- **Java 8+**: Programming language
- **REST API**: HTTP-based API design
- **WebSocket** (Optional): Real-time communication

## 🤝 Contributing

Contributions are welcome! To contribute:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

Please ensure:
- Code follows the project's style guidelines
- You've added tests for new features
- All tests pass (`mvn test`)

## 📝 License

This project is open source and available under the [MIT License](LICENSE).

## 🆘 Troubleshooting

### Issue: Kafka Connection Refused

**Solution**: Ensure Kafka is running on `localhost:9092`
```bash
# Check if Kafka is running
bin/kafka-broker-api-versions.sh --bootstrap-server localhost:9092
```

### Issue: Topic Not Found

**Solution**: Create the required Kafka topic
```bash
bin/kafka-topics.sh --create --topic delivery-location \
  --bootstrap-server localhost:9092
```

### Issue: Port Already in Use

**Solution**: Change the port in `application.properties`
```properties
server.port=8080  # Change this to an available port
```

## 📞 Support

For questions or issues, please:
- Open an issue on [GitHub Issues](https://github.com/anushkax2311/Delivery_agent/issues)
- Check existing documentation
- Review Kafka documentation at [kafka.apache.org](https://kafka.apache.org/documentation/)

## 🔗 References

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [Spring for Apache Kafka](https://spring.io/projects/spring-kafka)

---

**Made with ❤️ by [anushkax2311](https://github.com/anushkax2311)**
