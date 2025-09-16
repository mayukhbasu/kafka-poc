package com.trade.kafkaroyalitycalculation.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.StockBelowThresholdEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockBelowThresholdEventProducer {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "stock-below-threshold-events";

    public void publish(StockBelowThresholdEvent event) {
        kafkaTemplate.send(TOPIC, event.getBookId() + "-" + event.getRegion(), event);
    }
}
