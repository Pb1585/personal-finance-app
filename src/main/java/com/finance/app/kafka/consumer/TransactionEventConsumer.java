package com.finance.app.kafka.consumer;

import com.finance.app.kafka.event.TransactionCreatedEvent;
import com.finance.app.notification.model.Notification;
import com.finance.app.notification.service.MailService;
import com.finance.app.notification.service.NotificationService;
import com.finance.app.notification.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final MailService mailService;
    private final SmsService smsService;
    private final NotificationService notificationService;

    @KafkaListener(topics = "${kafka.topics.transaction-created}", groupId = "transaction-notification-group")
    public void handleInAppNotification(TransactionCreatedEvent event) {
        String title = "INCOME".equals(event.getType()) ? "💰 Income Recorded" : "💸 Expense Recorded";
        String message = String.format("$%.2f %s in %s - %s",
                event.getAmount(), event.getType().toLowerCase(),
                event.getCategory(), event.getDescription());
        notificationService.createNotification(event.getUserId(), title, message,
                Notification.NotificationType.TRANSACTION);
    }

    @KafkaListener(topics = "${kafka.topics.transaction-created}", groupId = "transaction-email-group")
    public void handleEmailNotification(TransactionCreatedEvent event) {
        mailService.sendTransactionEmail(event.getUserEmail(), event.getUserFullName(),
                event.getType(), event.getAmount(), event.getCategory(), event.getDescription());
    }

    @KafkaListener(topics = "${kafka.topics.transaction-created}", groupId = "transaction-sms-group")
    public void handleSmsNotification(TransactionCreatedEvent event) {
        smsService.sendTransactionSms(event.getUserPhone(), event.getType(),
                event.getAmount(), event.getCategory());
    }
}
