package com.finance.app.budget.service;

import com.finance.app.auth.model.User;
import com.finance.app.auth.repository.UserRepository;
import com.finance.app.budget.dto.BudgetDto;
import com.finance.app.budget.model.Budget;
import com.finance.app.budget.repository.BudgetRepository;
import com.finance.app.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    @Transactional
    public BudgetDto.Response createBudget(String email, BudgetDto.CreateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Budget budget = Budget.builder()
                .user(user)
                .category(request.getCategory())
                .limitAmount(request.getLimitAmount())
                .period(request.getPeriod())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        return toResponse(budgetRepository.save(budget));
    }

    public List<BudgetDto.Response> getBudgets(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        return budgetRepository.findByUserIdAndActiveTrue(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BudgetDto.Response getBudget(String email, Long budgetId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, user.getId())
                .orElseThrow(() -> new ApiException("Budget not found", HttpStatus.NOT_FOUND));
        return toResponse(budget);
    }

    @Transactional
    public void deleteBudget(String email, Long budgetId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, user.getId())
                .orElseThrow(() -> new ApiException("Budget not found", HttpStatus.NOT_FOUND));
        budget.setActive(false);
        budgetRepository.save(budget);
    }

    private BudgetDto.Response toResponse(Budget b) {
        BudgetDto.Response r = new BudgetDto.Response();
        r.setId(b.getId());
        r.setCategory(b.getCategory());
        r.setLimitAmount(b.getLimitAmount());
        r.setSpentAmount(b.getSpentAmount());
        BigDecimal remaining = b.getLimitAmount().subtract(b.getSpentAmount());
        r.setRemainingAmount(remaining);
        double pct = b.getSpentAmount().divide(b.getLimitAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
        r.setUsagePercentage(pct);
        r.setPeriod(b.getPeriod());
        r.setStartDate(b.getStartDate());
        r.setEndDate(b.getEndDate());
        r.setActive(b.isActive());
        r.setCreatedAt(b.getCreatedAt());
        return r;
    }
}
