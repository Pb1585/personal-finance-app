package com.finance.app.budget.service;

import com.finance.app.auth.model.User;
import com.finance.app.auth.repository.UserRepository;
import com.finance.app.budget.dto.BudgetDto;
import com.finance.app.budget.model.Budget;
import com.finance.app.budget.repository.BudgetRepository;
import com.finance.app.common.exception.ApiException;
import com.finance.app.kafka.event.BudgetAlertEvent;
import com.finance.app.kafka.producer.FinanceEventProducer;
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
    private final FinanceEventProducer eventProducer;

    // Alert thresholds: 80% warning, 100% exceeded
    private static final double ALERT_THRESHOLD_WARNING = 80.0;
    private static final double ALERT_THRESHOLD_EXCEEDED = 100.0;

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

    /**
     * Called by the budget-check consumer when a transaction is created.
     * Updates the spent amount and fires an alert if thresholds are crossed.
     */
    @Transactional
    public void updateSpentAmount(Long userId, String category, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        budgetRepository.findByUserIdAndActiveTrue(userId).stream()
                .filter(b -> b.getCategory().equalsIgnoreCase(category))
                .forEach(budget -> {
                    double previousPct = calcPercentage(budget.getSpentAmount(), budget.getLimitAmount());
                    budget.setSpentAmount(budget.getSpentAmount().add(amount));
                    double newPct = calcPercentage(budget.getSpentAmount(), budget.getLimitAmount());
                    budgetRepository.save(budget);

                    // Fire alert only when crossing a threshold (not on every update)
                    boolean crossedWarning = previousPct < ALERT_THRESHOLD_WARNING && newPct >= ALERT_THRESHOLD_WARNING;
                    boolean crossedExceeded = previousPct < ALERT_THRESHOLD_EXCEEDED && newPct >= ALERT_THRESHOLD_EXCEEDED;

                    if (crossedWarning || crossedExceeded) {
                        eventProducer.publishBudgetAlert(new BudgetAlertEvent(
                                userId, user.getEmail(), user.getFullName(),
                                budget.getId(), budget.getCategory(),
                                budget.getSpentAmount(), budget.getLimitAmount(), newPct));
                    }
                });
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

    private double calcPercentage(BigDecimal spent, BigDecimal limit) {
        if (limit.compareTo(BigDecimal.ZERO) == 0) return 0;
        return spent.divide(limit, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
    }

    private BudgetDto.Response toResponse(Budget b) {
        BudgetDto.Response r = new BudgetDto.Response();
        r.setId(b.getId());
        r.setCategory(b.getCategory());
        r.setLimitAmount(b.getLimitAmount());
        r.setSpentAmount(b.getSpentAmount());
        r.setRemainingAmount(b.getLimitAmount().subtract(b.getSpentAmount()));
        r.setUsagePercentage(calcPercentage(b.getSpentAmount(), b.getLimitAmount()));
        r.setPeriod(b.getPeriod());
        r.setStartDate(b.getStartDate());
        r.setEndDate(b.getEndDate());
        r.setActive(b.isActive());
        r.setCreatedAt(b.getCreatedAt());
        return r;
    }
}
