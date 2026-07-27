package com.notification.Notification.Service.Service;

import com.notification.Notification.Service.DTO.Response.NotificationResponse;
import com.notification.Notification.Service.DTO.Response.PagedResponse;
import com.notification.Notification.Service.Kafka.Events.ExpenseCreatedEvent;
import com.notification.Notification.Service.Kafka.Events.PasswordResetEvent;
import com.notification.Notification.Service.Kafka.Events.VerificationEmailEvent;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    void handlePasswordReset(PasswordResetEvent event);

    void handleVerificationEmail(VerificationEmailEvent event);

    void handleExpenseCreated(ExpenseCreatedEvent event);

    PagedResponse<NotificationResponse> getNotifications(String userId, Pageable pageable);
}
