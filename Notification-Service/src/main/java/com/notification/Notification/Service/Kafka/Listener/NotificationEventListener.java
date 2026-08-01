package com.notification.Notification.Service.Kafka.Listener;

import com.notification.Notification.Service.Constants.MQConstant;
import com.notification.Notification.Service.Kafka.Events.ExpenseCreatedEvent;
import com.notification.Notification.Service.Kafka.Events.PasswordResetEvent;
import com.notification.Notification.Service.Kafka.Events.VerificationEmailEvent;
import com.notification.Notification.Service.Service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = MQConstant.PASSWORD_RESET_TOPIC)
    public void onPasswordReset(PasswordResetEvent event) {
        LOGGER.info("Received PasswordResetEvent for userId={}", event.getUserId());
        notificationService.handlePasswordReset(event);
    }
    @KafkaListener(topics = MQConstant.EMAIL_VERIFICATION_TOPIC)
    public void onVerificationEmail(VerificationEmailEvent event) {
        LOGGER.info("Received VerificationEmailEvent for userId={}", event.getUserId());
        notificationService.handleVerificationEmail(event);
    }

//    @KafkaListener(topics = MQConstant.EXPENSE_CREATED_TOPIC)
//    public void onExpenseCreated(ExpenseCreatedEvent event) {
//        LOGGER.info("Received ExpenseCreatedEvent for userId={}, expenseId={}", event.getUserId(), event.getExpenseId());
//        notificationService.handleExpenseCreated(event);
//    }
}
