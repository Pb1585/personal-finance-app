package com.finance.app.goal.dto;

import com.finance.app.goal.model.Goal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class GoalDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Goal name is required")
        private String name;

        private String description;

        @NotNull(message = "Target amount is required")
        @Positive(message = "Target amount must be positive")
        private BigDecimal targetAmount;

        @NotNull(message = "Target date is required")
        private LocalDate targetDate;
    }

    @Data
    public static class ContributeRequest {
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private BigDecimal amount;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal targetAmount;
        private BigDecimal currentAmount;
        private double progressPercentage;
        private LocalDate targetDate;
        private Goal.GoalStatus status;
        private LocalDateTime createdAt;
    }
}
