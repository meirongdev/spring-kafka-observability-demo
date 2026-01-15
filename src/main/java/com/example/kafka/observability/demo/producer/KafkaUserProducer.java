package com.example.kafka.observability.demo.producer;

import com.example.kafka.observability.demo.model.UserRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class KafkaUserProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaUserProducer.class);
    private static final String TOPIC = "users";

    private final ReactiveKafkaProducerTemplate<String, Object> kafkaTemplate;

    public KafkaUserProducer(ReactiveKafkaProducerTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public Mono<Void> sendUser(UserRecord user) {
        log.info("Sending user: {}", user);
        return kafkaTemplate.send(TOPIC, user.id(), user)
                .doOnSuccess(result -> log.info("Successfully sent user to topic {} partition {} at offset {}",
                        result.recordMetadata().topic(),
                        result.recordMetadata().partition(),
                        result.recordMetadata().offset()))
                .doOnError(ex -> log.error("Failed to send user", ex))
                .then();
    }
}
