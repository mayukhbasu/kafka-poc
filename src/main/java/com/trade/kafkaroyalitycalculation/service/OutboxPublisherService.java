package com.trade.kafkaroyalitycalculation.service;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trade.kafkaroyalitycalculation.entity.OutboxEventEntity;
import com.trade.kafkaroyalitycalculation.kafka.events.BookSoldEvent;
import com.trade.kafkaroyalitycalculation.kafka.producer.BookSoldEventProducer;
import com.trade.kafkaroyalitycalculation.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisherService {

    private final OutboxEventRepository outboxRepo;
    private final BookSoldEventProducer producer;

    // ✅ Inject Spring Boot’s ObjectMapper (with JavaTimeModule pre-registered)
    private final ObjectMapper objectMapper;

    @Scheduled(fixedRate = 5000) // every 5 sec
    @Transactional
    public void publishOutboxEvents() {
        log.info("Inside publish outbox event ");
        List<OutboxEventEntity> events = outboxRepo.findTop10ByStatusOrderByCreatedAtAsc("NEW");
        log.info("events are  {}", events);

        for (OutboxEventEntity e : events) {
            try {
                if ("BookSoldEvent".equals(e.getEventType())) {
                    BookSoldEvent event = objectMapper.readValue(e.getPayload(), BookSoldEvent.class);
                    log.info("The event is {}", event);
                    producer.publish(event);

                    e.setStatus("SENT");
                    outboxRepo.save(e);
                    log.info("✅ Outbox event published: {}", e.getId());
                }
            } catch (JsonProcessingException ex) {
                e.setStatus("FAILED");
                outboxRepo.save(e);
                log.error("❌ Failed to publish outbox event {}", e.getId(), ex);
            }
        }
    }
}