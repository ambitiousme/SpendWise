package com.expense.Expense.Service.Controller;

import com.expense.Expense.Service.DTO.Request.ExpenseRequest;
import com.expense.Expense.Service.DTO.Response.ExpenseResponse;
import com.expense.Expense.Service.DTO.Response.ExpenseSummaryResponse;
import com.expense.Expense.Service.DTO.Response.MonthlyTrend;
import com.expense.Expense.Service.DTO.Response.PagedResponse;
import com.expense.Expense.Service.Enum.Category;
import com.expense.Expense.Service.Enum.PaymentMethod;
import com.expense.Expense.Service.Security.CurrentUser;
import com.expense.Expense.Service.Service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/expenses")
@Tag(name = "Expenses", description = "Create, browse, and analyze personal expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @Operation(summary = "Add a new expense")
    public ResponseEntity<ExpenseResponse> createExpense(@CurrentUser String userId,
                                                          @Valid @RequestBody ExpenseRequest request) {
        return new ResponseEntity<>(expenseService.createExpense(userId, request), HttpStatus.CREATED);
    }

    @GetMapping("/{expenseId}")
    @Operation(summary = "Get a single expense by id")
    public ResponseEntity<ExpenseResponse> getExpense(@CurrentUser String userId,
                                                       @PathVariable String expenseId) {
        return ResponseEntity.ok(expenseService.getExpense(userId, expenseId));
    }

    @GetMapping
    @Operation(summary = "List expenses with optional filters, search, sorting, and pagination")
    public ResponseEntity<PagedResponse<ExpenseResponse>> listExpenses(
            @CurrentUser String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "expenseDate", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(
                expenseService.listExpenses(userId, from, to, category, paymentMethod, search, pageable)
        );
    }

    @PutMapping("/{expenseId}")
    @Operation(summary = "Update an existing expense you own")
    public ResponseEntity<ExpenseResponse> updateExpense(@CurrentUser String userId,
                                                          @PathVariable String expenseId,
                                                          @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(expenseService.updateExpense(userId, expenseId, request));
    }

    @DeleteMapping("/{expenseId}")
    @Operation(summary = "Delete an expense you own")
    public ResponseEntity<Void> deleteExpense(@CurrentUser String userId, @PathVariable String expenseId) {
        expenseService.deleteExpense(userId, expenseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    @Operation(summary = "Total spend, category breakdown, and top items for a date range")
    public ResponseEntity<ExpenseSummaryResponse> getSummary(
            @CurrentUser String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        return ResponseEntity.ok(expenseService.getSummary(userId, from, to));
    }

    @GetMapping("/trend")
    @Operation(summary = "Monthly spend totals for the last N months (default 6)")
    public ResponseEntity<List<MonthlyTrend>> getMonthlyTrend(
            @CurrentUser String userId,
            @RequestParam(defaultValue = "6") int months) {

        return ResponseEntity.ok(expenseService.getMonthlyTrend(userId, months));
    }
}
