package com.expense.Expense.Service.Service;

import com.expense.Expense.Service.DTO.Request.ExpenseRequest;
import com.expense.Expense.Service.DTO.Response.ExpenseResponse;
import com.expense.Expense.Service.DTO.Response.ExpenseSummaryResponse;
import com.expense.Expense.Service.DTO.Response.MonthlyTrend;
import com.expense.Expense.Service.DTO.Response.PagedResponse;
import com.expense.Expense.Service.Enum.Category;
import com.expense.Expense.Service.Enum.PaymentMethod;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface ExpenseService {

    ExpenseResponse createExpense(String userId, ExpenseRequest request);

    ExpenseResponse getExpense(String userId, String expenseId);

    PagedResponse<ExpenseResponse> listExpenses(String userId, LocalDateTime from, LocalDateTime to,
                                                 Category category, PaymentMethod paymentMethod,
                                                 String search, Pageable pageable);

    ExpenseResponse updateExpense(String userId, String expenseId, ExpenseRequest request);

    void deleteExpense(String userId, String expenseId);

    ExpenseSummaryResponse getSummary(String userId, LocalDateTime from, LocalDateTime to);

    List<MonthlyTrend> getMonthlyTrend(String userId, int months);
}
