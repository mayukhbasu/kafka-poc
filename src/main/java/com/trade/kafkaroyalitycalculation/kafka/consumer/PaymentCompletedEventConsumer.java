package com.trade.kafkaroyalitycalculation.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.PaymentCompletedEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PaymentCompletedEventConsumer {
    
    @KafkaListener(topics = "payment-completed-events", groupId = "invoice-group", containerFactory = "kafkaListenerContainerFactory")
    public void consume(PaymentCompletedEvent event) {
        log.info("💳 Consumed PaymentCompletedEvent: {}", event);
    }
}
