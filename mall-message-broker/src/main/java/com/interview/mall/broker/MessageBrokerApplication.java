package com.interview.mall.broker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@SpringBootApplication
public class MessageBrokerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MessageBrokerApplication.class, args);
    }

    @Bean
    KafkaAdmin.NewTopics topics() {
        return new KafkaAdmin.NewTopics(
                TopicBuilder.name("mall.order.created").partitions(1).replicas(1).build()
        );
    }
}
