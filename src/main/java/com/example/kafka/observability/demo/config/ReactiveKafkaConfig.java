package com.example.kafka.observability.demo.config;

import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import reactor.kafka.sender.SenderOptions;

import java.util.Map;
import io.micrometer.observation.ObservationRegistry;

@Configuration
public class ReactiveKafkaConfig {

    @Bean
    public ReactiveKafkaProducerTemplate<String, Object> reactiveKafkaProducerTemplate(KafkaProperties properties,
            ObservationRegistry observationRegistry) {
        Map<String, Object> props = properties.buildProducerProperties(null);
        ReactiveKafkaProducerTemplate<String, Object> template = new ReactiveKafkaProducerTemplate<>(
                SenderOptions.<String, Object>create(props).withObservation(observationRegistry));
        return template;
    }
}
