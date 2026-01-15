package com.example.kafka.observability.demo.controller;

import com.example.kafka.observability.demo.model.OrderRecord;
import com.example.kafka.observability.demo.producer.KafkaOrderProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class OrderController {

    private final KafkaOrderProducer producer;

    public OrderController(KafkaOrderProducer producer) {
        this.producer = producer;
    }

    // curl -X POST -H "Content-Type: application/json" -d '{"id":1,"name":"Order
    // 1"}' http://localhost:8080/orders
    // curl -X POST -H "Content-Type: application/json" -d '{"id":1,"name":"Order
    // 1","sku":"fail"}' http://localhost:8080/orders
    @PostMapping("/orders")
    public Mono<Void> sendOrder(@RequestBody OrderRecord order) {
        return producer.sendOrder(order);
    }
}
