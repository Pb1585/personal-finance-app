package com.finance.app.budget.dto;

import com.finance.app.budget.model.Budget;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BudgetDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Category is required")
        private String category;

        @NotNull(message = "Limit amount is required")
        @Positive(message = "Limit amount must be positive")
        private BigDecimal limitAmount;

        @NotNull(message = "Budget period is required")
        private Budget.BudgetPeriod period;

        @NotNull(message = "Start date is required")
        private LocalDate startDate;

        @NotNull(message = "End date is required")
        private LocalDate endDate;
    }

    @Data
    public static class Response {
        private Long id;
        private String category;
        private BigDecimal limitAmount;
        private BigDecimal spentAmount;
        private BigDecimal remainingAmount;
        private double usagePercentage;
        private Budget.BudgetPeriod period;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean active;
        private LocalDateTime createdAt;
    }
}
