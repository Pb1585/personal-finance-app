package com.finance.app.kafka.consumer;

import com.finance.app.kafka.event.TransactionCreatedEvent;
import com.finance.app.notification.model.Notification;
import com.finance.app.notification.service.MailService;
import com.finance.app.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final MailService mailService;
    private final NotificationService notificationService;

    // ── In-app notification group ─────────────────────────────────────────────
    @KafkaListener(
            topics = "${kafka.topics.transaction-created}",
            groupId = "transaction-notification-group"
    )
    public void handleInAppNotification(TransactionCreatedEvent event) {
        log.info("TransactionEventConsumer [notification] received: txnId={}", event.getTransactionId());

        String title = event.getType().equals("INCOME") ? "💰 Income Recorded" : "💸 Expense Recorded";
        String message = String.format("$%.2f %s in %s - %s",
                event.getAmount(), event.getType().toLowerCase(),
                event.getCategory(), event.getDescription());

        notificationService.createNotification(
                event.getUserId(), title, message, Notification.NotificationType.TRANSACTION);
    }

    // ── Email notification group ──────────────────────────────────────────────
    @KafkaListener(
            topics = "${kafka.topics.transaction-created}",
            groupId = "transaction-email-group"
    )
    public void handleEmailNotification(TransactionCreatedEvent event) {
        log.info("TransactionEventConsumer [email] received: txnId={}", event.getTransactionId());

        mailService.sendTransactionEmail(
                event.getUserEmail(),
                event.getUserFullName(),
                event.getType(),
                event.getAmount(),
                event.getCategory(),
                event.getDescription()
        );
    }
}
