package com.finance.app.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoalAchievedEvent {
    private Long userId;
    private String userEmail;
    private String userFullName;
    private String userPhone;
    private Long goalId;
    private String goalName;
    private BigDecimal targetAmount;
    private LocalDateTime occurredAt = LocalDateTime.now();

    public GoalAchievedEvent(Long userId, String userEmail, String userFullName, String userPhone,
                              Long goalId, String goalName, BigDecimal targetAmount) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.userFullName = userFullName;
        this.goalId = goalId;
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.userPhone = userPhone;
    }
}
