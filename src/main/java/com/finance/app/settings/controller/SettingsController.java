package com.finance.app.settings.controller;

import com.finance.app.auth.repository.UserRepository;
import com.finance.app.common.exception.ApiException;
import com.finance.app.common.response.ApiResponse;
import com.finance.app.settings.model.UserSettings;
import com.finance.app.settings.repository.UserSettingsRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/settings")
@RequiredArgsConstructor
@Tag(name = "Settings", description = "User settings APIs")
@SecurityRequirement(name = "bearerAuth")
public class SettingsController {

    private final UserSettingsRepository settingsRepository;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get user settings")
    public ResponseEntity<ApiResponse<UserSettings>> getSettings(
            @AuthenticationPrincipal UserDetails userDetails) {
        var user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserSettings defaultSettings = UserSettings.builder().user(user).build();
                    return settingsRepository.save(defaultSettings);
                });
        return ResponseEntity.ok(ApiResponse.success(settings));
    }

    @PutMapping
    @Operation(summary = "Update user settings")
    @Transactional
    public ResponseEntity<ApiResponse<UserSettings>> updateSettings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateSettingsRequest request) {
        var user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseGet(() -> UserSettings.builder().user(user).build());

        if (request.getDefaultCurrency() != null) settings.setDefaultCurrency(request.getDefaultCurrency());
        if (request.getLanguage() != null) settings.setLanguage(request.getLanguage());
        if (request.getTimezone() != null) settings.setTimezone(request.getTimezone());
        if (request.getEmailNotifications() != null) settings.setEmailNotifications(request.getEmailNotifications());
        if (request.getBudgetAlerts() != null) settings.setBudgetAlerts(request.getBudgetAlerts());
        if (request.getGoalReminders() != null) settings.setGoalReminders(request.getGoalReminders());

        return ResponseEntity.ok(ApiResponse.success(settingsRepository.save(settings), "Settings updated"));
    }

    @Data
    public static class UpdateSettingsRequest {
        private String defaultCurrency;
        private String language;
        private String timezone;
        private Boolean emailNotifications;
        private Boolean budgetAlerts;
        private Boolean goalReminders;
    }
}
