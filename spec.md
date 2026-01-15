Project Specification: Kafka Best Practices with Java 25 & Spring Boot 3
1. Project Overview
A production-ready blueprint demonstrating asynchronous message processing. It uses Java 25 (LTS) to leverage structured concurrency and virtual threads, integrated with Spring Boot’s Observation API for seamless monitoring.

2. Technical Stack
Runtime: Java 25 (LTS)

Framework: Spring Boot 3.4.x (or latest 3.x)

Messaging: Spring Kafka 3.3.x

Observability: Micrometer Observation, OpenTelemetry (OTLP), Prometheus

Infrastructure: Docker & Docker Compose

3. Best Practices & Key Features
A. Producer (Reliability & Tracing)
Observation: Enable spring.kafka.template.observation-enabled=true to automatically create spans for every send() operation.

Async Handling: Use CompletableFuture for non-blocking result handling.

Reliability: Use acks=all and idempotence=true (default in 3.x).

B. Consumer (Scalability & Fault Tolerance)
Virtual Threads: Enable spring.threads.virtual.enabled=true so each Kafka listener runs on a lightweight virtual thread.

Poison Pill Protection: Wrap your value-deserializer with ErrorHandlingDeserializer.

Non-blocking Retry: Use @RetryableTopic for exponential backoff without blocking the main partition.

DltHandler: A dedicated method to capture messages that fail all retry attempts.

C. Monitoring (The "Golden Signals")
Metrics: Expose Kafka metrics via /actuator/prometheus.

Tracing: Export traces via OTLP to a collector (e.g., Zipkin or Jaeger).

4. Setup Guide (For Gemini CLI)
Provide the following instructions to your code generator:

Step 1: Project Metadata (pom.xml)
Include these key dependencies:

spring-boot-starter-actuator, spring-kafka

micrometer-registry-prometheus

micrometer-tracing-bridge-otel

opentelemetry-exporter-otlp

Step 2: Configuration (application.yml)
YAML

spring:
  application:
    name: kafka-observability-demo
  threads:
    virtual:
      enabled: true # Java 25 Virtual Threads
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      observation-enabled: true
    consumer:
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.ErrorHandlingDeserializer
      observation-enabled: true
      properties:
        spring.deserializer.value.delegate.class: org.springframework.kafka.support.serializer.JsonDeserializer
        spring.json.trusted.packages: "*"
    listener:
      observation-enabled: true

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,otlp
  tracing:
    sampling:
      probability: 1.0
  otlp:
    tracing:
      endpoint: http://localhost:4318/v1/traces
Step 3: Core Implementation
Model: OrderRecord(String id, String sku, int quantity).

Producer Service: KafkaOrderProducer using KafkaTemplate.

Consumer Service: OrderListener decorated with:

Java

@RetryableTopic(
    attempts = "3",
    backoff = @Backoff(delay = 1000, multiplier = 2.0),
    dltStrategy = DltStrategy.FAIL_ON_ERROR
)
@KafkaListener(topics = "orders")
DltHandler: Method handleDlt to log terminal failures.

Step 4: Infrastructure (docker-compose.yml)
Define a stack containing:

Kafka & KRaft: (e.g., confluentinc/cp-kafka:7.6.0)

Prometheus: To scrape /actuator/prometheus.

Zipkin/Jaeger: For trace visualization.

5. Verification Checklist
Tracing: Run the app, send a message, and find the trace in Zipkin. You should see a span starting from the Producer and continuing into the Consumer.

Metrics: Check http://localhost:8080/actuator/prometheus for spring_kafka_listener_seconds_max.

Error Flow: Send a message that triggers a RuntimeException. Observe the log for "Retry 1", "Retry 2", and finally the DLT handler.
