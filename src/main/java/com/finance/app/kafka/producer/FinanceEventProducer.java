package com.finance.app.kafka.producer;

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

    public void publishTransactionCreated(TransactionCreatedEvent event) {
        try {
            kafkaTemplate.send(transactionCreatedTopic, String.valueOf(event.getUserId()), event);
            log.info("Published TransactionCreatedEvent for user: {}", event.getUserId());
        } catch (Exception e) {
            log.error("Failed to publish TransactionCreatedEvent: {}", e.getMessage());
        }
    }
}
