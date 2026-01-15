package com.example.kafka.observability.demo.controller;

import com.example.kafka.observability.demo.model.UserRecord;
import com.example.kafka.observability.demo.producer.KafkaUserProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final KafkaUserProducer producer;

    public UserController(KafkaUserProducer producer) {
        this.producer = producer;
    }

    // curl -X POST http://localhost:8080/users -H "Content-Type: application/json"
    // -d '{"id": "1", "name": "John Doe", "email": "john.doe@example.com"}'
    @PostMapping("/users")
    public void sendUser(@RequestBody UserRecord user) {
        producer.sendUser(user);
    }
}
