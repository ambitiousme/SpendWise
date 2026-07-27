package com.notification.Notification.Service.Sender;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ConsoleNotificationSender implements NotificationSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsoleNotificationSender.class);

    @Override
    public void send(String recipient, String subject, String message) {
        LOGGER.info("[NOTIFICATION] To: {} | Subject: {} | Message: {}", recipient, subject, message);
    }
}
