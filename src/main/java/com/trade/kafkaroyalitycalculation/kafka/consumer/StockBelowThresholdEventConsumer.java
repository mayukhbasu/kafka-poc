package com.trade.kafkaroyalitycalculation.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.StockBelowThresholdEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class StockBelowThresholdEventConsumer {
    
    @KafkaListener(topics = "stock-below-threshold-events", groupId = "procurement-group", containerFactory = "kafkaListenerContainerFactory")
    public void consume(StockBelowThresholdEvent event) {
        log.info("⚠️ Consumed StockBelowThresholdEvent: {}", event);
        // TODO: trigger procurement or send notification
    }
}
