package com.example.kafka.observability.demo.producer;

import com.example.kafka.observability.demo.model.OrderRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.SenderResult;

@Service
public class KafkaOrderProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderProducer.class);
    private static final String TOPIC = "orders";

    private final ReactiveKafkaProducerTemplate<String, Object> kafkaTemplate;

    public KafkaOrderProducer(ReactiveKafkaProducerTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public Mono<Void> sendOrder(OrderRecord order) {
        log.info("Sending order: {}", order);
        return kafkaTemplate.send(TOPIC, order.id(), order)
                .doOnSuccess(result -> log.info("Successfully sent message to topic {} partition {} at offset {}",
                        result.recordMetadata().topic(),
                        result.recordMetadata().partition(),
                        result.recordMetadata().offset()))
                .doOnError(ex -> log.error("Failed to send message", ex))
                .then();
    }
}
