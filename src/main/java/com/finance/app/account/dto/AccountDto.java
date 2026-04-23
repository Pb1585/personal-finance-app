package com.finance.app.account.dto;

import com.finance.app.account.model.Account;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Account name is required")
        private String name;

        @NotNull(message = "Account type is required")
        private Account.AccountType type;

        private BigDecimal initialBalance = BigDecimal.ZERO;
        private String currency = "USD";
        private String description;
    }

    @Data
    public static class UpdateRequest {
        private String name;
        private String description;
        private Boolean active;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private Account.AccountType type;
        private BigDecimal balance;
        private String currency;
        private String description;
        private boolean active;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class SummaryResponse {
        private BigDecimal totalBalance;
        private int totalAccounts;
        private java.util.List<Response> accounts;
    }
}
