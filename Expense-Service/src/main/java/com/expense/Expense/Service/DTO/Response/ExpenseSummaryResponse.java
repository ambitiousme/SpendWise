package com.expense.Expense.Service.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseSummaryResponse {
    private LocalDateTime from;
    private LocalDateTime to;
    private BigDecimal totalAmount;
    private long totalTransactions;
    private List<CategoryBreakdown> byCategory;
    private List<TopItem> topItems;
}
