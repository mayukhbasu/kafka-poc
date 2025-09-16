package com.trade.kafkaroyalitycalculation.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.PaymentCompletedEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentCompletedEventProducer {
    
    private KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "payment-completed-events";

    public void publish(PaymentCompletedEvent event) {
        kafkaTemplate.send(TOPIC, event.getOrderId(), event);
    }
}
