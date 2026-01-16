package com.example.kafka.observability.demo.consumer;

import com.example.kafka.observability.demo.model.OrderRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

@Service
public class OrderListener {

    private static final Logger log = LoggerFactory.getLogger(OrderListener.class);

    @RetryableTopic(kafkaTemplate = "jsonKafkaTemplate", attempts = "3", backoff = @Backoff(delay = 1000, multiplier = 2.0), dltStrategy = DltStrategy.FAIL_ON_ERROR)
    @KafkaListener(topics = "orders", groupId = "orders-group", properties = "json.value.type=com.example.kafka.observability.demo.model.OrderRecord")
    public void listen(OrderRecord order, Acknowledgment acknowledgment) {
        log.info("Received order: {}", order);

        // Simulate a processing error for specific orders
        if ("fail".equalsIgnoreCase(order.sku())) {
            throw new RuntimeException("Simulating processing failure for SKU 'fail'");
        }

        log.info("Successfully processed order: {}", order.id());
        acknowledgment.acknowledge();
    }

    @DltHandler
    public void handleDlt(OrderRecord order, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            Acknowledgment acknowledgment) {
        log.error("DLT Received: Failed to process order {} from topic {}", order, topic);
        // Here you would typically move the message to a quarantine, notify an
        // operator, etc.
        acknowledgment.acknowledge();
    }
}
