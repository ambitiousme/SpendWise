package com.expense.Expense.Service.DTO.Request;

import com.expense.Expense.Service.Enum.Category;
import com.expense.Expense.Service.Enum.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseRequest {

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotBlank(message = "Item name is required")
    @Size(max = 255, message = "Item name cannot exceed 255 characters")
    private String item;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @DecimalMin(value = "0.0", inclusive = true, message = "Unit price cannot be negative")
    private BigDecimal unitPrice;

    // Optional: if omitted, computed as unitPrice * quantity (unitPrice must be provided in that case)
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;

    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code, e.g. INR")
    private String currency;

    private Category category;

    private PaymentMethod paymentMethod;

    @NotNull(message = "Expense date/time is required")
    @PastOrPresent(message = "Expense date cannot be in the future")
    private LocalDateTime expenseDate;
}
