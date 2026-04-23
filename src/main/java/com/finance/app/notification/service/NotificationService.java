package com.finance.app.notification.service;

import com.finance.app.auth.model.User;
import com.finance.app.auth.repository.UserRepository;
import com.finance.app.common.exception.ApiException;
import com.finance.app.notification.model.Notification;
import com.finance.app.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createNotification(Long userId, String title, String message,
                                    Notification.NotificationType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .build();

        notificationRepository.save(notification);
        log.info("In-app notification created for userId={} type={}", userId, type);
    }
}
