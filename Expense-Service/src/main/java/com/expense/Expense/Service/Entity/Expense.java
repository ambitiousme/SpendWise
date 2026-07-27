package com.expense.Expense.Service.Entity;

import com.expense.Expense.Service.Enum.Category;
import com.expense.Expense.Service.Enum.PaymentMethod;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "expenses",
        indexes = {
                @Index(name = "idx_expense_user_id", columnList = "userId"),
                @Index(name = "idx_expense_user_date", columnList = "userId, expenseDate")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String expenseId;

    // Owner of the expense. Populated from the X-User-Id header the Gateway injects
    // after validating the caller's JWT -- never trusted from the request body.
    @Column(nullable = false, updatable = false)
    private String userId;

    @Column(nullable = false, length = 500)
    private String description;

    // The item purchased, e.g. "Basmati Rice"
    @Column(nullable = false)
    private String item;

    // How many units of the item were purchased/consumed
    @Column(nullable = false)
    private Integer quantity;

    // Optional per-unit price; if supplied and amount isn't, amount = unitPrice * quantity
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;

    // Total amount actually spent on this expense entry
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(length = 3, nullable = false)
    @Builder.Default
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Category category = Category.OTHER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    // When the expense actually happened (not when it was recorded)
    @Column(nullable = false)
    private LocalDateTime expenseDate;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
