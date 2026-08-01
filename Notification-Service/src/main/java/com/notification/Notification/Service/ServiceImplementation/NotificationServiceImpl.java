package com.notification.Notification.Service.ServiceImplementation;

import com.notification.Notification.Service.Constants.NotificationConstants;
import com.notification.Notification.Service.DTO.Response.NotificationResponse;
import com.notification.Notification.Service.DTO.Response.PagedResponse;
import com.notification.Notification.Service.Entity.Notification;
import com.notification.Notification.Service.Enum.Channel;
import com.notification.Notification.Service.Enum.NotificationStatus;
import com.notification.Notification.Service.Enum.NotificationType;
import com.notification.Notification.Service.Kafka.Events.ExpenseCreatedEvent;
import com.notification.Notification.Service.Kafka.Events.PasswordResetEvent;
import com.notification.Notification.Service.Kafka.Events.VerificationEmailEvent;
import com.notification.Notification.Service.Repository.NotificationRepository;
import com.notification.Notification.Service.Sender.NotificationSender;
import com.notification.Notification.Service.Service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private static final BigDecimal LARGE_EXPENSE_THRESHOLD = new BigDecimal("5000");

    private final NotificationRepository notificationRepository;
    private final NotificationSender notificationSender;

    public NotificationServiceImpl(NotificationRepository notificationRepository, NotificationSender notificationSender) {
        this.notificationRepository = notificationRepository;
        this.notificationSender = notificationSender;
    }

    @Override
    public void handlePasswordReset(PasswordResetEvent event) {

        if (alreadyProcessed(NotificationType.PASSWORD_RESET, event.getResetLink())) {
            return;
        }

        String subject = NotificationConstants.RESET_PASSWORD_SUBJECT;
        String message = "Hi " + event.getName() + ", use this link to reset your password: "
                + event.getResetLink() + ". This link expires in 15 minutes.";

        deliverAndRecord(event.getUserId(), NotificationType.PASSWORD_RESET, Channel.EMAIL,
                event.getEmail(), subject, message, event.getResetLink(),NotificationConstants.RESET_PASSWORD_BODY, NotificationConstants.RESET_PASSWORD_HEADER);
    }

    @Override
    public void handleVerificationEmail(VerificationEmailEvent event) {

        if (alreadyProcessed(NotificationType.EMAIL_VERIFICATION, event.getVerificationLink())) {
            return;
        }

        String subject = NotificationConstants.EMAIL_VERIFICATION_SUBJECT;
        String message = "Hi " + event.getUsername() + ", please verify your email: " + event.getVerificationLink();

        deliverAndRecord(event.getUserId(), NotificationType.EMAIL_VERIFICATION, Channel.EMAIL,
                event.getEmail(), subject, message, event.getVerificationLink(), NotificationConstants.EMAIL_VERIFICATION_BODY, NotificationConstants.EMAIL_VERIFICATION_HEADER);
    }

    @Override
    public void handleExpenseCreated(ExpenseCreatedEvent event) {

        if (alreadyProcessed(NotificationType.EXPENSE_ALERT, event.getExpenseId())) {
            return;
        }

        String subject = NotificationConstants.EXPENSE_CREATED_HEADER;
        String message = String.format("%s %s spent on %s.", event.getAmount(), event.getCurrency(), event.getCategory());

        if (event.getAmount() != null && event.getAmount().compareTo(LARGE_EXPENSE_THRESHOLD) > 0) {
            message += " That's a larger-than-usual expense -- worth a look at your monthly summary.";
        }

        deliverAndRecord(event.getUserId(), NotificationType.EXPENSE_ALERT, Channel.IN_APP,
                event.getUserId(), subject, message, event.getExpenseId(), NotificationConstants.EXPENSE_CREATED_BODY, NotificationConstants.EXPENSE_CREATED_HEADER);
    }

    @Override
    public PagedResponse<NotificationResponse> getNotifications(String userId, Pageable pageable) {
        return PagedResponse.from(
                notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, NotificationStatus.SENT, pageable)
                        .map(this::toResponse)
        );
    }

    private boolean alreadyProcessed(NotificationType type, String sourceReference) {
        boolean exists = notificationRepository.existsByTypeAndSourceReference(type, sourceReference);
        if (exists) {
            LOGGER.info("Skipping already-processed {} event for sourceReference={} (Kafka redelivery)", type, sourceReference);
        }
        return exists;
    }

    private void deliverAndRecord(String userId, NotificationType type, Channel channel, String recipient,
                                   String subject, String message, String sourceReference, String body, String header) {

        NotificationStatus status;
        try {
            notificationSender.send(recipient, subject, message);
            status = NotificationStatus.SENT;
        } catch (Exception ex) {
            LOGGER.warn("Failed to deliver {} notification to {}: {}", type, recipient, ex.getMessage());
            status = NotificationStatus.FAILED;
        }

        Notification notification = Notification.builder()
                .userId(userId)
                .type(type)
                .channel(channel)
                .recipient(recipient)
                .subject(subject)
                .message(message)
                .status(status)
                .sourceReference(sourceReference)
                .body(body)
                .header(header)
                .build();

        try {
            notificationRepository.save(notification);
        } catch (DataIntegrityViolationException ex) {
            LOGGER.info("Duplicate notification for type={} sourceReference={} ignored", type, sourceReference);
        }
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .type(notification.getType())
                .channel(notification.getChannel())
                .recipient(notification.getRecipient())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .header(notification.getHeader())
                .body(notification.getBody())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
