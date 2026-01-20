# Hands-on Spring Cloud Stream 

A production-style, event-driven demo showcasing the **outbox pattern** with [Spring Cloud Stream](https://spring.io/projects/spring-cloud-stream), **Kafka**, and **Postgres**.  
Built for hands-on learning and as a reference for real-world architectures.

---

## 🚀 Project Overview

**Scenario:**  
When a new order is submitted, it is stored in Postgres and simultaneously triggers a Kafka event via the outbox pattern. A payment service listens to this event, processes the payment, and emits a payment status event. This flow models typical microservices communication with reliability, consistency, and clear separation of concerns.

**Stack:**
- Java 17, Spring Boot 3.x, Spring Cloud Stream (Kafka binder)
- Postgres, Kafka (official), Testcontainers
- Docker Compose for dev environment
- Functional (Supplier, Function, Consumer) event style
- Outbox for reliable message publishing

---

## 🏗️ Architecture

```
    [order-service]
  +-------------------+
  |  REST: POST /orders|
  |   - Save Order     |
  |   - Save Outbox evt|
  |      ↘             |
  |  outbox publisher  |           (Kafka: order-created)
  +-------------------+----------------------------+
                                                   |
                                             [payment-service]
                                      +-------------------------------+
                                      | Consumer: order-created      |
                                      | - Process Payment            |
                                      | - Produce payment-status evt |
                                      +-------------------------------+
                                                   |
                                         (Kafka: payment-status)
```

---

## 📦 Project Structure

```
hands-on-spring-cloud-stream/
│
├── order-service/         # REST API, Outbox pattern, Kafka producer (functional)
├── payment-service/       # Kafka consumer/producer (functional), payment processor
├── docker-compose.yml     # Kafka, Zookeeper, Postgres, Kafka UI, pgAdmin
└── README.md
```

---

## 🐳 Local Development Setup

### 1. Clone the repo

```bash
git clone https://github.com/<your-username>/hands-on-spring-cloud-streams.git
cd hands-on-spring-cloud-streams
```

### 2. Start Infrastructure

```bash
docker compose up -d
```
- Starts Kafka (`localhost:9092`), Postgres (`localhost:5432`)
- Kafka UI: [http://localhost:8080](http://localhost:8080)
- pgAdmin: [http://localhost:5050](http://localhost:5050) (`admin@admin.com` / `admin`)

### 3. Run Services

Open two terminals:

```bash
# Terminal 1
cd order-service
mvnw spring-boot:run

# Terminal 2
cd payment-service
mvnw spring-boot:run
```

*Services will connect to local Kafka/Postgres automatically.*

---

## 💡 How To Test

1. **Submit an Order:**

   ```bash
   curl -X POST -H "Content-Type: application/json" \
     -d '{"userId":"user1", "amount":100.0, "currency":"USD"}' \
     http://localhost:8081/orders
   ```
   *(Change port if you configure `order-service` on a different port)*

2. **Check Results:**
    - `order-service` logs: order saved, outbox event published
    - `payment-service` logs: event received, payment-status published
    - Kafka UI: View `order-created` & `payment-status` topics/events
    - pgAdmin: Inspect `orders` and `outbox_events` tables

3. **Get Order Status:**

   ```bash
   curl http://localhost:8081/orders/1
   ```

4. **Simulate a Failed Payment:**

   ```bash
   curl -X POST -H "Content-Type: application/json" \
     -d '{"userId":"user2", "amount":-10.0, "currency":"USD"}' \
     http://localhost:8081/orders
   ```

---

## 🎯 Key Features

- **Outbox Pattern:** Reliable event emission with "transactional outbox" written to DB and published to Kafka.
- **Spring Cloud Stream Functional Style:** Modern approach using `Supplier`, `Function`, and `Consumer` beans.
- **Idempotent Messaging:** Kafka producer idempotence and partition-keying on entity ID.
- **Cross-Service Orchestration:** Orders and payments as separate, decoupled services.
- **Integration Tests:** [Testcontainers](https://www.testcontainers.org/) for Kafka/Postgres in CI/local tests.
- **Monitoring:** Kafka UI for message inspection & pgAdmin for DB inspection.

---

## ⚙️ Configuration Reference

### Environment variables (default for local/dev):

| Parameter       | order-service                                    | payment-service                 |
|-----------------|--------------------------------------------------|----------------------------------|
| DB URL          | `jdbc:postgresql://localhost:5432/kafka-streams` | N/A (by default)              |
| Kafka brokers   | `localhost:9092`                                 | `localhost:9092`                 |

*When running in Docker network, use `postgres:5432` and `kafka:9092`.*

### Profiles

- Default config is for local host. For Docker/Kubernetes, profile `docker` rewires to Docker network hostnames:
    ```yaml
    spring:
      config:
        activate:
          on-profile: docker
      datasource:
        url: jdbc:postgresql://postgres:5432/demo_db
      cloud:
        stream:
          kafka:
            binder:
              brokers: kafka:9092
    ```

---

## 🙌 Notes / Variations

- **Alternative event wiring:** Instead of the functional API, you can use `StreamBridge` or even plain `@KafkaListener`/`KafkaTemplate`, but functional is the recommended Cloud Stream approach.
- **Outbox pattern:** Here, polling is used (no Debezium or log-based CDC). This is simpler and transparent for educational purposes.
- **Topics:** Kafka will auto-create, but you can pre-provision via Kafka UI if you like.
- **Payments:** For demo, business logic is purposely naive. Expand as needed!

---

## 📚 Resources

- [Spring Cloud Stream Docs](https://docs.spring.io/spring-cloud-stream/docs/current/reference/html/)
- [Outbox Pattern](https://microservices.io/patterns/data/transactional-outbox.html)
- [Testcontainers Java](https://www.testcontainers.org/)
- [Kafka UI](https://github.com/provectus/kafka-ui)

---

## 🤝 License

MIT — feel free to use for learning or in your own projects.