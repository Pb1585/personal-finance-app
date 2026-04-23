package com.finance.app.kafka.producer;

import com.finance.app.kafka.event.BudgetAlertEvent;
import com.finance.app.kafka.event.GoalAchievedEvent;
import com.finance.app.kafka.event.TransactionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinanceEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.transaction-created}")
    private String transactionCreatedTopic;

    @Value("${kafka.topics.budget-alert}")
    private String budgetAlertTopic;

    @Value("${kafka.topics.goal-achieved}")
    private String goalAchievedTopic;

    public void publishTransactionCreated(TransactionCreatedEvent event) {
        send(transactionCreatedTopic, String.valueOf(event.getUserId()), event);
    }

    public void publishBudgetAlert(BudgetAlertEvent event) {
        send(budgetAlertTopic, String.valueOf(event.getUserId()), event);
    }

    public void publishGoalAchieved(GoalAchievedEvent event) {
        send(goalAchievedTopic, String.valueOf(event.getUserId()), event);
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish to topic {}: {}", topic, ex.getMessage());
                    } else {
                        log.info("Published to topic={} partition={} offset={}",
                                topic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
