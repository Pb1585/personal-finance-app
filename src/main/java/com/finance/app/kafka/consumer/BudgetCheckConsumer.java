package com.finance.app.kafka.consumer;

import com.finance.app.budget.service.BudgetService;
import com.finance.app.kafka.event.TransactionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetCheckConsumer {

    private final BudgetService budgetService;

    @KafkaListener(
            topics = "${kafka.topics.transaction-created}",
            groupId = "budget-check-group"
    )
    public void handleTransactionForBudget(TransactionCreatedEvent event) {
        log.info("BudgetCheckConsumer received: txnId={} type={} category={}",
                event.getTransactionId(), event.getType(), event.getCategory());

        // Only update budget for EXPENSE transactions
        if ("EXPENSE".equals(event.getType())) {
            budgetService.updateSpentAmount(
                    event.getUserId(),
                    event.getCategory(),
                    event.getAmount());
        }
    }
}
