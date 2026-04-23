package com.finance.app.kafka.consumer;

import com.finance.app.kafka.event.TransactionCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FinanceEventConsumer {

    @KafkaListener(topics = "${kafka.topics.transaction-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeTransactionCreated(TransactionCreatedEvent event) {
        log.info("Received TransactionCreatedEvent: txnId={}, userId={}, amount={}, type={}",
                event.getTransactionId(), event.getUserId(), event.getAmount(), event.getType());
        // TODO: trigger budget check, notification, analytics
    }
}
