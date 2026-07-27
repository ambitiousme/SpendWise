package com.expense.Expense.Service.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopItem {
    private String item;
    private BigDecimal totalSpent;
    private long timesPurchased;
}
