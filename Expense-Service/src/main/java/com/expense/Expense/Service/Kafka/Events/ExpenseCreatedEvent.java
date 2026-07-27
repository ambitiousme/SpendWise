package com.expense.Expense.Service.Kafka.Events;

import com.expense.Expense.Service.Enum.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseCreatedEvent {
    private String expenseId;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private Category category;
    private LocalDateTime expenseDate;
}
