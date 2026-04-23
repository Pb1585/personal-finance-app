package com.finance.app.notification.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.name:Personal Finance App}")
    private String appName;

    // ── Generic send ──────────────────────────────────────────────────────────

    @Async
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent to {} | subject: {}", to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    // ── Welcome email ─────────────────────────────────────────────────────────

    @Async
    public void sendWelcomeEmail(String to, String fullName) {
        String subject = "Welcome to " + appName + "!";
        String body = buildWelcomeHtml(fullName);
        sendHtmlEmail(to, subject, body);
    }

    // ── Budget alert email ────────────────────────────────────────────────────

    @Async
    public void sendBudgetAlertEmail(String to, String fullName, String category,
                                     BigDecimal spent, BigDecimal limit, double percentage) {
        String subject = "⚠️ Budget Alert: " + category + " at " + (int) percentage + "%";
        String body = buildBudgetAlertHtml(fullName, category, spent, limit, percentage);
        sendHtmlEmail(to, subject, body);
    }

    // ── Goal achieved email ───────────────────────────────────────────────────

    @Async
    public void sendGoalAchievedEmail(String to, String fullName, String goalName, BigDecimal targetAmount) {
        String subject = "🎉 Goal Achieved: " + goalName;
        String body = buildGoalAchievedHtml(fullName, goalName, targetAmount);
        sendHtmlEmail(to, subject, body);
    }

    // ── Transaction confirmation email ────────────────────────────────────────

    @Async
    public void sendTransactionEmail(String to, String fullName, String type,
                                     BigDecimal amount, String category, String description) {
        String subject = "Transaction Recorded: " + type + " of $" + amount;
        String body = buildTransactionHtml(fullName, type, amount, category, description);
        sendHtmlEmail(to, subject, body);
    }

    // ── Password changed email ────────────────────────────────────────────────

    @Async
    public void sendPasswordChangedEmail(String to, String fullName) {
        String subject = "Your password was changed";
        String body = buildPasswordChangedHtml(fullName);
        sendHtmlEmail(to, subject, body);
    }

    // ── HTML builders ─────────────────────────────────────────────────────────

    private String buildWelcomeHtml(String fullName) {
        return baseTemplate("Welcome to " + appName + "! 👋",
                "Hi " + fullName + ",",
                "Your account has been created successfully. You can now start tracking your finances, "
                + "set budgets, create savings goals, and get insights into your spending habits.",
                "Get Started",
                "#");
    }

    private String buildBudgetAlertHtml(String fullName, String category,
                                         BigDecimal spent, BigDecimal limit, double percentage) {
        String level = percentage >= 100 ? "🔴 Exceeded" : "⚠️ Warning";
        String body = String.format(
                "Hi %s,<br><br>Your <b>%s</b> budget has reached <b>%.0f%%</b>.<br><br>"
                + "<table style='border-collapse:collapse;width:100%%'>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Spent</td><td style='padding:8px;border:1px solid #ddd'><b>$%s</b></td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Limit</td><td style='padding:8px;border:1px solid #ddd'><b>$%s</b></td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Status</td><td style='padding:8px;border:1px solid #ddd'><b>%s</b></td></tr>"
                + "</table>",
                fullName, category, percentage, spent, limit, level);
        return wrapInTemplate("Budget Alert: " + category, body);
    }

    private String buildGoalAchievedHtml(String fullName, String goalName, BigDecimal targetAmount) {
        String body = String.format(
                "Hi %s,<br><br>Congratulations! 🎉 You have achieved your goal <b>%s</b>!<br><br>"
                + "You saved <b>$%s</b>. Keep up the great work!",
                fullName, goalName, targetAmount);
        return wrapInTemplate("Goal Achieved! 🎉", body);
    }

    private String buildTransactionHtml(String fullName, String type,
                                         BigDecimal amount, String category, String description) {
        String emoji = type.equals("INCOME") ? "💰" : type.equals("EXPENSE") ? "💸" : "🔄";
        String body = String.format(
                "Hi %s,<br><br>A new transaction has been recorded on your account.<br><br>"
                + "<table style='border-collapse:collapse;width:100%%'>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Type</td><td style='padding:8px;border:1px solid #ddd'>%s %s</td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Amount</td><td style='padding:8px;border:1px solid #ddd'><b>$%s</b></td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Category</td><td style='padding:8px;border:1px solid #ddd'>%s</td></tr>"
                + "<tr><td style='padding:8px;border:1px solid #ddd'>Description</td><td style='padding:8px;border:1px solid #ddd'>%s</td></tr>"
                + "</table>",
                fullName, emoji, type, amount, category, description);
        return wrapInTemplate("Transaction Recorded", body);
    }

    private String buildPasswordChangedHtml(String fullName) {
        return baseTemplate("Password Changed",
                "Hi " + fullName + ",",
                "Your password was successfully changed. If you did not make this change, "
                + "please contact support immediately.",
                "Contact Support",
                "#");
    }

    private String baseTemplate(String heading, String greeting, String content,
                                  String btnText, String btnUrl) {
        String body = greeting + "<br><br>" + content;
        return wrapInTemplate(heading, body);
    }

    private String wrapInTemplate(String heading, String content) {
        return "<!DOCTYPE html><html><body style='font-family:Arial,sans-serif;background:#f4f4f4;margin:0;padding:0'>"
                + "<div style='max-width:600px;margin:40px auto;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,0.1)'>"
                + "<div style='background:#2563eb;padding:24px;text-align:center'>"
                + "<h1 style='color:#fff;margin:0;font-size:22px'>" + appName + "</h1></div>"
                + "<div style='padding:32px'>"
                + "<h2 style='color:#1e293b;margin-top:0'>" + heading + "</h2>"
                + "<p style='color:#475569;line-height:1.6'>" + content + "</p></div>"
                + "<div style='background:#f8fafc;padding:16px;text-align:center;color:#94a3b8;font-size:12px'>"
                + "© 2026 " + appName + " · You received this because you have an account with us."
                + "</div></div></body></html>";
    }
}
