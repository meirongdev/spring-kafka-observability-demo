package com.example.kafka.observability.demo.producer;

import com.example.kafka.observability.demo.model.OrderRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaOrderProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderProducer.class);
    private static final String TOPIC = "orders";

    private final KafkaTemplate<String, OrderRecord> kafkaTemplate;

    public KafkaOrderProducer(KafkaTemplate<String, OrderRecord> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrder(OrderRecord order) {
        log.info("Sending order: {}", order);
        CompletableFuture<Void> future = kafkaTemplate.send(TOPIC, order.id(), order)
                .thenAccept(result -> {
                    if (result != null) {
                        log.info("Successfully sent message to topic {} partition {} at offset {}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                })
                .exceptionally(ex -> {
                    log.error("Failed to send message", ex);
                    return null;
                });
    }
}
