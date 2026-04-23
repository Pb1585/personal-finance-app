package com.finance.app.notification.service;

import com.finance.app.common.config.TwilioConfig;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsService {

    private final TwilioConfig twilioConfig;

    // ── Generic send ──────────────────────────────────────────────────────────

    @Async
    public void sendSms(String toPhoneNumber, String messageBody) {
        if (!twilioConfig.isEnabled()) {
            log.info("SMS skipped (disabled) → to={} body={}", toPhoneNumber, messageBody);
            return;
        }
        if (toPhoneNumber == null || toPhoneNumber.isBlank()) {
            log.warn("SMS skipped — phone number is empty");
            return;
        }
        try {
            Message message = Message.creator(
                    new PhoneNumber(toPhoneNumber),
                    new PhoneNumber(twilioConfig.getPhoneNumber()),
                    messageBody
            ).create();

            log.info("SMS sent → to={} sid={} status={}", toPhoneNumber, message.getSid(), message.getStatus());
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", toPhoneNumber, e.getMessage());
        }
    }

    // ── Welcome SMS ───────────────────────────────────────────────────────────

    @Async
    public void sendWelcomeSms(String toPhoneNumber, String fullName) {
        String body = String.format(
                "Hi %s! Welcome to Personal Finance App. Start tracking your finances today. 💰",
                fullName);
        sendSms(toPhoneNumber, body);
    }

    // ── Transaction SMS ───────────────────────────────────────────────────────

    @Async
    public void sendTransactionSms(String toPhoneNumber, String type,
                                    BigDecimal amount, String category) {
        String emoji = "INCOME".equals(type) ? "💰" : "💸";
        String body = String.format(
                "%s %s: $%.2f in %s recorded on your account.",
                emoji, type, amount, category);
        sendSms(toPhoneNumber, body);
    }

    // ── Budget alert SMS ──────────────────────────────────────────────────────

    @Async
    public void sendBudgetAlertSms(String toPhoneNumber, String category,
                                    BigDecimal spent, BigDecimal limit, double percentage) {
        String level = percentage >= 100 ? "EXCEEDED 🔴" : "WARNING ⚠️";
        String body = String.format(
                "Budget %s: %s budget at %.0f%% ($%.2f / $%.2f). Review your spending.",
                level, category, percentage, spent, limit);
        sendSms(toPhoneNumber, body);
    }

    // ── Goal achieved SMS ─────────────────────────────────────────────────────

    @Async
    public void sendGoalAchievedSms(String toPhoneNumber, String goalName, BigDecimal targetAmount) {
        String body = String.format(
                "🎉 Congratulations! You achieved your goal '%s' of $%.2f. Keep it up!",
                goalName, targetAmount);
        sendSms(toPhoneNumber, body);
    }

    // ── Password changed SMS ──────────────────────────────────────────────────

    @Async
    public void sendPasswordChangedSms(String toPhoneNumber) {
        String body = "🔒 Your Personal Finance App password was changed. " +
                "If this wasn't you, contact support immediately.";
        sendSms(toPhoneNumber, body);
    }
}
