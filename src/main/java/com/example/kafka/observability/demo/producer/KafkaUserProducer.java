package com.example.kafka.observability.demo.producer;

import com.example.kafka.observability.demo.model.UserRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaUserProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaUserProducer.class);
    private static final String TOPIC = "users";

    private final KafkaTemplate<String, UserRecord> kafkaTemplate;

    public KafkaUserProducer(KafkaTemplate<String, UserRecord> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUser(UserRecord user) {
        log.info("Sending user: {}", user);
        CompletableFuture<Void> future = kafkaTemplate.send(TOPIC, user.id(), user)
                .thenAccept(result -> {
                    if (result != null) {
                        log.info("Successfully sent user to topic {} partition {} at offset {}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                })
                .exceptionally(ex -> {
                    log.error("Failed to send user", ex);
                    return null;
                });
    }
}
