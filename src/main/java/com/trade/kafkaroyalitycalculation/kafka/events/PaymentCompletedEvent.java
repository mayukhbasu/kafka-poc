package com.trade.kafkaroyalitycalculation.kafka.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCompletedEvent {
    
    private String orderId;
    private BigDecimal totalAmount;
    private String currency;
    private String paymentRef;
    private LocalDateTime paidAt;

    private String correlationId;
    private String source; // default: PaymentService
}
