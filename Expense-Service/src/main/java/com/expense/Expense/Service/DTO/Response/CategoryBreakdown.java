package com.expense.Expense.Service.DTO.Response;

import com.expense.Expense.Service.Enum.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryBreakdown {
    private Category category;
    private BigDecimal totalAmount;
    private long transactionCount;
}
