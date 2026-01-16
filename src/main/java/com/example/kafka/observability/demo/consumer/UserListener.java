package com.example.kafka.observability.demo.consumer;

import com.example.kafka.observability.demo.model.UserRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.kafka.support.Acknowledgment;

@Service
public class UserListener {

    private static final Logger log = LoggerFactory.getLogger(UserListener.class);

    @KafkaListener(topics = "users", groupId = "users-group", properties = {
            "spring.deserializer.value.delegate.class=org.springframework.kafka.support.serializer.JsonDeserializer",
            "spring.json.value.default.type=com.example.kafka.observability.demo.model.UserRecord",
            "spring.json.trusted.packages=*"
    })
    public void listen(UserRecord user, Acknowledgment acknowledgment) {
        log.info("Received user: {}", user);

        // Process user...
        if (user.id().equals("  fail")) {
            throw new RuntimeException("Simulating processing failure for user 'fail'");
        }
        acknowledgment.acknowledge();
    }
}
