package com.example.kafka.observability.demo.producer;

import com.example.kafka.observability.demo.model.UserRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaUserProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaUserProducer.class);
    private static final String TOPIC = "users";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaUserProducer(@Qualifier("stringKafkaTemplate") KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendUser(UserRecord user) {
        log.info("Sending user: {}", user);
        try {
            String userJson = objectMapper.writeValueAsString(user);
            kafkaTemplate.send(TOPIC, user.id(), userJson)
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
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize user", e);
        }
    }
}
