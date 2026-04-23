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
    private String userEmail;
    private String userFullName;
    private BigDecimal amount;
    private String type;
    private String category;
    private String description;
    private String userPhone;
    private LocalDateTime occurredAt = LocalDateTime.now();

    public TransactionCreatedEvent(Long transactionId, Long userId, String userEmail,
                                    String userFullName, String userPhone, BigDecimal amount,
                                    String type, String category, String description) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.userFullName = userFullName;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.userPhone = userPhone;
    }
}
