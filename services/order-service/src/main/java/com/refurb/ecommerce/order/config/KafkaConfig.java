package com.refurb.ecommerce.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {
    @Bean
    NewTopic paymentEventsTopic(@Value("${app.kafka.payment-topic}") String topic) {
        return new NewTopic(topic, 3, (short) 1);
    }
}

