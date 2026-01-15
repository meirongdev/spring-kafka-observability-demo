package com.example.kafka.observability.demo.consumer;

import com.example.kafka.observability.demo.model.UserRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class UserListener {

    private static final Logger log = LoggerFactory.getLogger(UserListener.class);

    @KafkaListener(topics = "users", groupId = "users-group", properties = "json.value.type=com.example.kafka.observability.demo.model.UserRecord")
    public void listen(UserRecord user) {
        log.info("Received user: {}", user);
        // Process user...
    }
}
