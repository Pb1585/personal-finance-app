package com.finance.app.transaction.dto;

import com.finance.app.transaction.model.Transaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionDto {

    @Data
    public static class CreateRequest {
        @NotNull(message = "Account ID is required")
        private Long accountId;

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        private BigDecimal amount;

        @NotNull(message = "Transaction type is required")
        private Transaction.TransactionType type;

        @NotBlank(message = "Category is required")
        private String category;

        @NotBlank(message = "Description is required")
        private String description;

        @NotNull(message = "Transaction date is required")
        private LocalDate transactionDate;

        private String merchantName;
        private String currency = "USD";
    }

    @Data
    public static class UpdateRequest {
        private BigDecimal amount;
        private String category;
        private String description;
        private LocalDate transactionDate;
        private String merchantName;
    }

    @Data
    public static class Response {
        private Long id;
        private Long accountId;
        private String accountName;
        private BigDecimal amount;
        private Transaction.TransactionType type;
        private String category;
        private String description;
        private LocalDate transactionDate;
        private String merchantName;
        private String currency;
        private boolean recurring;
        private LocalDateTime createdAt;
    }
}
