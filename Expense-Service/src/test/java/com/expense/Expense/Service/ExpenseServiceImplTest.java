package com.expense.Expense.Service;

import com.expense.Expense.Service.DTO.Request.ExpenseRequest;
import com.expense.Expense.Service.Entity.Expense;
import com.expense.Expense.Service.Exception.ExpenseNotFoundException;
import com.expense.Expense.Service.Exception.InvalidExpenseDataException;
import com.expense.Expense.Service.Kafka.ExpenseEventProducer;
import com.expense.Expense.Service.Mapper.ExpenseMapper;
import com.expense.Expense.Service.Repository.ExpenseRepository;
import com.expense.Expense.Service.ServiceImplementation.ExpenseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private ExpenseMapper expenseMapper;

    @Mock
    private ExpenseEventProducer expenseEventProducer;

    private ExpenseServiceImpl expenseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        expenseService = new ExpenseServiceImpl(expenseRepository, expenseMapper, expenseEventProducer);
    }

    @Test
    void createExpense_usesAmountDirectlyWhenProvided() {
        ExpenseRequest request = new ExpenseRequest();
        request.setDescription("Weekly groceries");
        request.setItem("Rice");
        request.setQuantity(2);
        request.setAmount(new BigDecimal("500.00"));
        request.setExpenseDate(LocalDateTime.now().minusHours(1));

        when(expenseRepository.save(any(Expense.class))).thenAnswer(inv -> inv.getArgument(0));

        expenseService.createExpense("user-1", request);

        // amount should be exactly what was provided, not recomputed from unit price
        var captor = org.mockito.ArgumentCaptor.forClass(Expense.class);
        org.mockito.Mockito.verify(expenseRepository).save(captor.capture());
        assertEquals(new BigDecimal("500.00"), captor.getValue().getAmount());
    }

    @Test
    void createExpense_computesAmountFromUnitPriceAndQuantityWhenAmountMissing() {
        ExpenseRequest request = new ExpenseRequest();
        request.setDescription("Fruit haul");
        request.setItem("Apples");
        request.setQuantity(3);
        request.setUnitPrice(new BigDecimal("40.00"));
        request.setExpenseDate(LocalDateTime.now().minusHours(1));

        when(expenseRepository.save(any(Expense.class))).thenAnswer(inv -> inv.getArgument(0));

        expenseService.createExpense("user-1", request);

        var captor = org.mockito.ArgumentCaptor.forClass(Expense.class);
        org.mockito.Mockito.verify(expenseRepository).save(captor.capture());
        assertEquals(new BigDecimal("120.00"), captor.getValue().getAmount());
    }

    @Test
    void createExpense_throwsWhenNeitherAmountNorUnitPriceProvided() {
        ExpenseRequest request = new ExpenseRequest();
        request.setDescription("Mystery expense");
        request.setItem("???");
        request.setQuantity(1);
        request.setExpenseDate(LocalDateTime.now().minusHours(1));

        assertThrows(InvalidExpenseDataException.class,
                () -> expenseService.createExpense("user-1", request));
    }

    @Test
    void getExpense_throwsNotFoundWhenExpenseBelongsToDifferentUser() {
        when(expenseRepository.findByExpenseIdAndUserId("expense-1", "user-2"))
                .thenReturn(Optional.empty());

        assertThrows(ExpenseNotFoundException.class,
                () -> expenseService.getExpense("user-2", "expense-1"));
    }
}
