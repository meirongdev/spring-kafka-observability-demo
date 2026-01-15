# Project Setup and Verification Guide

Your project has been generated based on the provided specification. Here is how you can run and verify it.

### 1. Start the Infrastructure

First, start the required services (Kafka, Prometheus, Jaeger) using Docker Compose.

```bash
docker-compose up -d
```

### 2. Run the Application

You can run the Spring Boot application using the Maven wrapper. The `--enable-preview` flag is required for Java 25 features.

```bash
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="--enable-preview"
```

### 3. Verification Checklist

Follow these steps to verify that all parts of the system are working correctly.

#### A. Send a Successful Message

Use `curl` to send a valid order. This message will be processed successfully.

```bash
curl -X POST http://localhost:8080/orders \
-H "Content-Type: application/json" \
-d '{"id": "order-1", "sku": "widget-a", "quantity": 100}'
```

**Verification:**
*   **Console Logs:** You should see logs from both the producer and the consumer indicating successful sending and processing.
*   **Tracing:**
    1.  Open the Jaeger UI at [http://localhost:16686](http://localhost:16686).
    2.  Select the `kafka-observability-demo` service.
    3.  You should find a trace for the `/orders` endpoint. It will contain two spans: one for the Kafka `send` operation (from the producer) and another for the Kafka `receive` operation (in the consumer). This confirms that tracing context is being propagated across Kafka topics.

#### B. Verify Metrics in Prometheus

1.  Open Prometheus at [http://localhost:9090](http://localhost:9090).
2.  In the expression bar, enter `spring_kafka_listener_seconds_max`.
3.  Execute the query. You should see metrics for the `OrderListener`. This confirms that Kafka consumer metrics are being exported correctly.

#### C. Test the Error Handling and DLT Flow

Now, send a "poison pill" message that will fail during processing. The `sku` "fail" is designed to trigger a `RuntimeException` in the consumer.

```bash
curl -X POST http://localhost:8080/orders \
-H "Content-Type: application/json" \
-d '{"id": "order-2", "sku": "fail", "quantity": 50}'
```

**Verification:**
*   **Console Logs:**
    1.  You will see the consumer attempt to process the message and fail.
    2.  You will then see log entries for "Retry 1" and "Retry 2" as Spring Kafka re-delivers the message based on the `@RetryableTopic` configuration.
    3.  After the final retry fails, you will see the `DLT Received` error message from the `handleDlt` method. This confirms that the non-blocking retry and DLT strategy are working as expected.

### 4. Stopping the Environment

To stop the application, press `CTRL+C` in the terminal where it's running. To stop the Docker containers, run:

```bash
docker-compose down
```
