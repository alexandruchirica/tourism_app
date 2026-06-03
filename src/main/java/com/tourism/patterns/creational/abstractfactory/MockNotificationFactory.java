package com.tourism.patterns.creational.abstractfactory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Factory concretă pentru mediul de development/test.
 * Activă când tourism.notification.provider=mock (default).
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "tourism.notification.provider", havingValue = "mock", matchIfMissing = true)
public class MockNotificationFactory implements NotificationFactory {

    @Override
    public NotificationMessage createEmailNotification() {
        return new MockEmailNotification();
    }

    @Override
    public NotificationMessage createSmsNotification() {
        return new MockSmsNotification();
    }

    @Slf4j
    static class MockEmailNotification implements NotificationMessage {
        @Override
        public void send(String recipient, String subject, String body) {
            log.info("[MOCK EMAIL] To: {} | Subject: {} | Body: {}", recipient, subject, body);
        }
        @Override public String getChannel() { return "EMAIL"; }
    }

    @Slf4j
    static class MockSmsNotification implements NotificationMessage {
        @Override
        public void send(String recipient, String subject, String body) {
            log.info("[MOCK SMS] To: {} | Message: {}", recipient, body);
        }
        @Override public String getChannel() { return "SMS"; }
    }
}
