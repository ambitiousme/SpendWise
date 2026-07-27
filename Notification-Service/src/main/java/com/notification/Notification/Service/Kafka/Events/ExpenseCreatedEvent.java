package com.notification.Notification.Service.Kafka.Events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseCreatedEvent {
    private String expenseId;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private String category; // kept as String: this service doesn't need Expense-Service's enum type
    private LocalDateTime expenseDate;
}
