package com.finance.app.kafka.consumer;

import com.finance.app.kafka.event.BudgetAlertEvent;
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
public class BudgetAlertConsumer {

    private final MailService mailService;
    private final NotificationService notificationService;

    // ── In-app notification ───────────────────────────────────────────────────
    @KafkaListener(
            topics = "${kafka.topics.budget-alert}",
            groupId = "budget-notification-group"
    )
    public void handleInAppNotification(BudgetAlertEvent event) {
        log.info("BudgetAlertConsumer [notification] received: category={} usage={}%",
                event.getCategory(), event.getUsagePercentage());

        String title = event.getUsagePercentage() >= 100
                ? "🔴 Budget Exceeded: " + event.getCategory()
                : "⚠️ Budget Alert: " + event.getCategory();

        String message = String.format("You have used %.0f%% ($%.2f of $%.2f) of your %s budget.",
                event.getUsagePercentage(), event.getSpentAmount(),
                event.getLimitAmount(), event.getCategory());

        notificationService.createNotification(
                event.getUserId(), title, message, Notification.NotificationType.BUDGET_ALERT);
    }

    // ── Email notification ────────────────────────────────────────────────────
    @KafkaListener(
            topics = "${kafka.topics.budget-alert}",
            groupId = "budget-email-group"
    )
    public void handleEmailNotification(BudgetAlertEvent event) {
        log.info("BudgetAlertConsumer [email] received: category={}", event.getCategory());

        mailService.sendBudgetAlertEmail(
                event.getUserEmail(),
                event.getUserFullName(),
                event.getCategory(),
                event.getSpentAmount(),
                event.getLimitAmount(),
                event.getUsagePercentage()
        );
    }
}
