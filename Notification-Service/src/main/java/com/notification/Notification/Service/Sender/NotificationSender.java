package com.notification.Notification.Service.Sender;

/**
 * Abstraction over actually delivering a notification. The default implementation
 * ({@link ConsoleNotificationSender}) just logs, so this project runs without needing real
 * SMTP/SMS credentials. Swap in a real provider (SendGrid, SES, Twilio, etc.) by implementing
 * this interface and marking it @Primary -- nothing in the service/listener layer changes.
 */
public interface NotificationSender {

    void send(String recipient, String subject, String message);
}
