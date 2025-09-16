package com.trade.kafkaroyalitycalculation.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.BookSoldEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DLQProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String DLQ_TOPIC = "book-sold-events-dlq";

    public void publish(BookSoldEvent event, Exception ex) {
        log.error("🚨 Sending event to DLQ due to error: {} | Event={}", ex.getMessage(), event);
        kafkaTemplate.send(DLQ_TOPIC, event.getOrderId(), event);
    }
}
