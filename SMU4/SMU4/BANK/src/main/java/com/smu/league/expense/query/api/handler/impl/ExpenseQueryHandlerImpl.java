package com.smu.league.expense.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expense.core.model.Expense;
import com.smu.league.expense.query.api.handler.ExpenseQueryHandler;
import com.smu.league.expense.query.api.repository.ExpenseRepository;
import com.smu.league.expense.query.api.response.ExpenseResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ExpenseQueryHandlerImpl implements ExpenseQueryHandler {
    private final ExpenseRepository expenseRepository;

    @Override
    public Flux<ExpenseResponse> findAll() {
        return expenseRepository.findAll()
                .flatMap(expense -> Mono.just(getExpense(expense)));
    }

    @Override
    public Mono<ExpenseResponse> findByCode(GetByCodeQuery query) {
        return expenseRepository.findByExpenseCode(query.code())
                .flatMap(expense -> Mono.just(getExpense(expense)));
    }

    private ExpenseResponse getExpense(Expense expense) {
        return new ExpenseResponse(
                expense.getExpenseId(),
                expense.getExpenseCode(),
                expense.getAmount(),
                expense.getStatus(),
                expense.getUserFullname(),
                expense.getExpenseDate(),
                expense.getLogCreatedAt(),
                expense.getLogCreatedDate(),
                expense.getLogCreatedMonth(),
                expense.getLogCreatedYear(),
                expense.getPharmaCode(),
                expense.getPharmaName()
        );
    }
}
