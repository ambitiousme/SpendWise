package com.expense.Expense.Service.ServiceImplementation;

import com.expense.Expense.Service.DTO.Request.ExpenseRequest;
import com.expense.Expense.Service.DTO.Response.*;
import com.expense.Expense.Service.Entity.Expense;
import com.expense.Expense.Service.Enum.Category;
import com.expense.Expense.Service.Enum.PaymentMethod;
import com.expense.Expense.Service.Exception.ExceptionConstants;
import com.expense.Expense.Service.Exception.ExpenseNotFoundException;
import com.expense.Expense.Service.Exception.InvalidExpenseDataException;
import com.expense.Expense.Service.Kafka.ExpenseEventProducer;
import com.expense.Expense.Service.Kafka.Events.ExpenseCreatedEvent;
import com.expense.Expense.Service.Mapper.ExpenseMapper;
import com.expense.Expense.Service.Repository.ExpenseRepository;
import com.expense.Expense.Service.Repository.ExpenseSpecifications;
import com.expense.Expense.Service.Service.ExpenseService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final ExpenseEventProducer expenseEventProducer;

    @Value("${expense.default-currency:INR}")
    private String defaultCurrency;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, ExpenseMapper expenseMapper,
                               ExpenseEventProducer expenseEventProducer) {
        this.expenseRepository = expenseRepository;
        this.expenseMapper = expenseMapper;
        this.expenseEventProducer = expenseEventProducer;
    }

    @Override
    @Transactional
    public ExpenseResponse createExpense(String userId, ExpenseRequest request) {

        BigDecimal amount = resolveAmount(request);

        Expense expense = Expense.builder()
                .userId(userId)
                .description(request.getDescription())
                .item(request.getItem())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .amount(amount)
                .currency(request.getCurrency() != null ? request.getCurrency().toUpperCase() : defaultCurrency)
                .category(request.getCategory() != null ? request.getCategory() : Category.OTHER)
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : PaymentMethod.CASH)
                .expenseDate(request.getExpenseDate())
                .build();

        Expense saved = expenseRepository.save(expense);

        expenseEventProducer.publishExpenseCreated(
                ExpenseCreatedEvent.builder()
                        .expenseId(saved.getExpenseId())
                        .userId(saved.getUserId())
                        .amount(saved.getAmount())
                        .currency(saved.getCurrency())
                        .category(saved.getCategory())
                        .expenseDate(saved.getExpenseDate())
                        .build()
        );

        return expenseMapper.toResponse(saved);
    }

    @Override
    public ExpenseResponse getExpense(String userId, String expenseId) {
        Expense expense = findOwnedExpense(userId, expenseId);
        return expenseMapper.toResponse(expense);
    }

    @Override
    public PagedResponse<ExpenseResponse> listExpenses(String userId, LocalDateTime from, LocalDateTime to,
                                                        Category category, PaymentMethod paymentMethod,
                                                        String search, Pageable pageable) {

        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidExpenseDataException(ExceptionConstants.INVALID_DATE_RANGE);
        }

        Page<Expense> page = expenseRepository.findAll(
                ExpenseSpecifications.filter(userId, from, to, category, paymentMethod, search),
                pageable
        );

        return PagedResponse.from(page.map(expenseMapper::toResponse));
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(String userId, String expenseId, ExpenseRequest request) {

        Expense expense = findOwnedExpense(userId, expenseId);

        expenseMapper.updateEntityFromRequest(request, expense);
        expense.setAmount(resolveAmount(request));

        if (request.getCurrency() != null) {
            expense.setCurrency(request.getCurrency().toUpperCase());
        }

        Expense saved = expenseRepository.save(expense);
        return expenseMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteExpense(String userId, String expenseId) {
        if (!expenseRepository.existsByExpenseIdAndUserId(expenseId, userId)) {
            throw new ExpenseNotFoundException(ExceptionConstants.EXPENSE_NOT_FOUND);
        }
        expenseRepository.deleteByExpenseIdAndUserId(expenseId, userId);
    }

    @Override
    public ExpenseSummaryResponse getSummary(String userId, LocalDateTime from, LocalDateTime to) {

        if (from.isAfter(to)) {
            throw new InvalidExpenseDataException(ExceptionConstants.INVALID_DATE_RANGE);
        }
        return null;

//        BigDecimal total = expenseRepository.sumAmountForUserBetween(userId, from, to);
//        long count = expenseRepository.countByUserIdAndExpenseDateBetween(userId, from, to);
//        List<CategoryBreakdown> byCategory = expenseRepository.categoryBreakdown(userId, from, to);
//        List<TopItem> topItems = expenseRepository.topItems(userId, from, to, PageRequest.of(0, 5));
//
//        return ExpenseSummaryResponse.builder()
//                .from(from)
//                .to(to)
//                .totalAmount(total)
//                .totalTransactions(count)
//                .byCategory(byCategory)
//                .topItems(topItems)
//                .build();
    }

    @Override
    public List<MonthlyTrend> getMonthlyTrend(String userId, int months) {
        LocalDateTime from = LocalDateTime.now().minusMonths(months).withDayOfMonth(1)
                .toLocalDate().atStartOfDay();
        // return expenseRepository.monthlyTrend(userId, from, PageRequest.of(0, months, Sort.unsorted()));
        return null;
    }

    private Expense findOwnedExpense(String userId, String expenseId) {
        return expenseRepository.findByExpenseIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ExpenseNotFoundException(ExceptionConstants.EXPENSE_NOT_FOUND));
    }

    // amount wins if provided; otherwise derive it from unitPrice * quantity
    private BigDecimal resolveAmount(ExpenseRequest request) {
        if (request.getAmount() != null) {
            return request.getAmount();
        }
        if (request.getUnitPrice() != null) {
            return request.getUnitPrice()
                    .multiply(BigDecimal.valueOf(request.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        throw new InvalidExpenseDataException(ExceptionConstants.AMOUNT_OR_UNIT_PRICE_REQUIRED);
    }
}
