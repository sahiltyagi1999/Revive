package com.refurb.ecommerce.order.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventPublisher {
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;
    private final String topic;

    public PaymentEventPublisher(KafkaTemplate<String, PaymentEvent> kafkaTemplate,
                                 @Value("${app.kafka.payment-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    // Observer pattern: notification-service reacts to this event without order-service knowing email delivery details.
    public void publish(PaymentEvent event) {
        kafkaTemplate.send(topic, event.orderId().toString(), event);
    }
}

