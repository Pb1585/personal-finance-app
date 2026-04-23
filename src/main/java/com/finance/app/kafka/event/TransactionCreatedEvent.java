package com.finance.app.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCreatedEvent {
    private Long transactionId;
    private Long userId;
    private BigDecimal amount;
    private String type;
    private String category;
    private LocalDateTime occurredAt = LocalDateTime.now();

    public TransactionCreatedEvent(Long transactionId, Long userId, BigDecimal amount, String type, String category) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.category = category;
    }
}
