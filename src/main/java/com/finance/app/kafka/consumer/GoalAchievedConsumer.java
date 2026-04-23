package com.finance.app.kafka.consumer;

import com.finance.app.kafka.event.GoalAchievedEvent;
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
public class GoalAchievedConsumer {

    private final MailService mailService;
    private final NotificationService notificationService;

    // ── In-app notification ───────────────────────────────────────────────────
    @KafkaListener(
            topics = "${kafka.topics.goal-achieved}",
            groupId = "goal-notification-group"
    )
    public void handleInAppNotification(GoalAchievedEvent event) {
        log.info("GoalAchievedConsumer [notification] received: goal={}", event.getGoalName());

        String title = "🎉 Goal Achieved: " + event.getGoalName();
        String message = String.format("Congratulations! You have reached your savings goal of $%.2f for '%s'.",
                event.getTargetAmount(), event.getGoalName());

        notificationService.createNotification(
                event.getUserId(), title, message, Notification.NotificationType.GOAL_ACHIEVED);
    }

    // ── Email notification ────────────────────────────────────────────────────
    @KafkaListener(
            topics = "${kafka.topics.goal-achieved}",
            groupId = "goal-email-group"
    )
    public void handleEmailNotification(GoalAchievedEvent event) {
        log.info("GoalAchievedConsumer [email] received: goal={}", event.getGoalName());

        mailService.sendGoalAchievedEmail(
                event.getUserEmail(),
                event.getUserFullName(),
                event.getGoalName(),
                event.getTargetAmount()
        );
    }
}
