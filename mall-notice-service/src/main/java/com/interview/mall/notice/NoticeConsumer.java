package com.interview.mall.notice;

import com.interview.mall.common.OrderCreatedMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NoticeConsumer {
    @KafkaListener(topics = "${app.kafka.topics.order-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderCreated(OrderCreatedMessage event) {
        System.out.printf("[notice-service] consume ORDER_CREATED from Kafka, send notice for user=%d order=%d amount=%s%n",
                event.userId(), event.orderId(), event.amount());
    }
}
