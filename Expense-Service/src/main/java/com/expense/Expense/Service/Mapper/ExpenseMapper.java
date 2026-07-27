package com.expense.Expense.Service.Mapper;

import com.expense.Expense.Service.DTO.Request.ExpenseRequest;
import com.expense.Expense.Service.DTO.Response.ExpenseResponse;
import com.expense.Expense.Service.Entity.Expense;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ExpenseMapper {

    ExpenseResponse toResponse(Expense expense);

    // Used for create/update: id, userId, amount and timestamps are set explicitly in the service layer
    void updateEntityFromRequest(ExpenseRequest request, @MappingTarget Expense expense);
}
