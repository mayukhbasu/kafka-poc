package com.trade.kafkaroyalitycalculation.kafka.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookSoldEvent {
    
    private String orderId;
    private String bookId;
    private String authorId;
    private String region;

    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime orderTime;

    private String correlationId;
    private String source; // default: OrderService
}
