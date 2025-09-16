package com.trade.kafkaroyalitycalculation.kafka.events;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockBelowThresholdEvent {
    private String bookId;
    private String region;
    private int currentStock;
    private int threshold;

    private LocalDateTime triggeredAt;

    private String correlationId;
    private String source; // default: InventoryService
}
