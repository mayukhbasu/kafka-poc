package com.trade.kafkaroyalitycalculation.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.BookSoldEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookSoldEventProducer {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "book-sold-events";

    public void publish(BookSoldEvent event) {
        kafkaTemplate.send(TOPIC, event.getOrderId(), event);
    }
}
