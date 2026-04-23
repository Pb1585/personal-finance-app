package com.finance.app.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetAlertEvent {
    private Long userId;
    private String userEmail;
    private String userFullName;
    private String userPhone;
    private Long budgetId;
    private String category;
    private BigDecimal spentAmount;
    private BigDecimal limitAmount;
    private double usagePercentage;
    private LocalDateTime occurredAt = LocalDateTime.now();

    public BudgetAlertEvent(Long userId, String userEmail, String userFullName, String userPhone,
                             Long budgetId, String category,
                             BigDecimal spentAmount, BigDecimal limitAmount, double usagePercentage) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.userFullName = userFullName;
        this.budgetId = budgetId;
        this.category = category;
        this.spentAmount = spentAmount;
        this.limitAmount = limitAmount;
        this.usagePercentage = usagePercentage;
        this.userPhone = userPhone;
    }
}
