package com.interview.mall.broker;

import com.interview.mall.common.ApiResponse;
import com.interview.mall.common.OrderCreatedMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageBrokerController {
    private final KafkaTemplate<String, OrderCreatedMessage> kafkaTemplate;
    private final String orderCreatedTopic;

    public MessageBrokerController(
            KafkaTemplate<String, OrderCreatedMessage> kafkaTemplate,
            @Value("${app.kafka.topics.order-created}") String orderCreatedTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderCreatedTopic = orderCreatedTopic;
    }

    @PostMapping("/messages/order-created")
    public ApiResponse<String> publish(@RequestBody OrderCreatedMessage event) {
        kafkaTemplate.send(orderCreatedTopic, String.valueOf(event.orderId()), event);
        System.out.printf("[message-broker] publish ORDER_CREATED to Kafka topic=%s event=%s%n", orderCreatedTopic, event);
        return ApiResponse.ok("published to kafka");
    }
}
