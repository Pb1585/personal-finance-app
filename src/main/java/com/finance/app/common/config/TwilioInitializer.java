package com.finance.app.common.config;

import com.twilio.Twilio;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class TwilioInitializer {

    private final TwilioConfig twilioConfig;

    @PostConstruct
    public void init() {
        if (twilioConfig.isEnabled()) {
            Twilio.init(twilioConfig.getAccountSid(), twilioConfig.getAuthToken());
            log.info("Twilio SMS service initialized with number: {}", twilioConfig.getPhoneNumber());
        } else {
            log.info("Twilio SMS service is disabled. Set TWILIO_ENABLED=true to activate.");
        }
    }
}
