//package com.notification.Notification.Service;
//
//import com.notification.Notification.Service.Entity.Notification;
//import com.notification.Notification.Service.Enum.NotificationType;
//import com.notification.Notification.Service.Kafka.Events.ExpenseCreatedEvent;
//import com.notification.Notification.Service.Kafka.Events.PasswordResetEvent;
//import com.notification.Notification.Service.Repository.NotificationRepository;
//import com.notification.Notification.Service.Sender.NotificationSender;
//import com.notification.Notification.Service.ServiceImplementation.NotificationServiceImpl;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//class NotificationServiceImplTest {
//
//    @Mock
//    private NotificationRepository notificationRepository;
//
//    @Mock
//    private NotificationSender notificationSender;
//
//    private NotificationServiceImpl notificationService;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        notificationService = new NotificationServiceImpl(notificationRepository, notificationSender);
//    }
//
//    @Test
//    void handlePasswordReset_skipsRedeliveredEventInsteadOfSendingTwice() {
//        PasswordResetEvent event = new PasswordResetEvent("user-1", "a@b.com", "alice", "https://localhost/reset?token=abc");
//
//        when(notificationRepository.existsByTypeAndSourceReference(NotificationType.PASSWORD_RESET, event.getResetLink()))
//                .thenReturn(true);
//
//        notificationService.handlePasswordReset(event);
//
//        verify(notificationSender, never()).send(anyString(), anyString(), anyString());
//        verify(notificationRepository, never()).save(any(Notification.class));
//    }
//
//    @Test
//    void handlePasswordReset_sendsAndPersistsWhenNotSeenBefore() {
//        PasswordResetEvent event = new PasswordResetEvent("user-1", "a@b.com", "alice", "https://localhost/reset?token=xyz");
//
//        when(notificationRepository.existsByTypeAndSourceReference(NotificationType.PASSWORD_RESET, event.getResetLink()))
//                .thenReturn(false);
//
//        notificationService.handlePasswordReset(event);
//
//        verify(notificationSender).send(eq("a@b.com"), anyString(), anyString());
//        verify(notificationRepository).save(any(Notification.class));
//    }
//
//    @Test
//    void handleExpenseCreated_addsBigSpendNudgeAboveThreshold() {
//        ExpenseCreatedEvent event = new ExpenseCreatedEvent(
//                "expense-1", "user-1", new BigDecimal("7000"), "INR", "SHOPPING", LocalDateTime.now());
//
//        when(notificationRepository.existsByTypeAndSourceReference(NotificationType.EXPENSE_ALERT, "expense-1"))
//                .thenReturn(false);
//
//        notificationService.handleExpenseCreated(event);
//
//        verify(notificationSender).send(eq("user-1"), anyString(), contains("larger-than-usual"));
//    }
//}
