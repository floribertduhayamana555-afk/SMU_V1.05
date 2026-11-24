package com.smu.league.expenseDet.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expenseDet.core.model.ExpenseDet;
import com.smu.league.expenseDet.query.api.handler.ExpenseDetQueryHandler;
import com.smu.league.expenseDet.query.api.repository.ExpenseDetRepository;
import com.smu.league.expenseDet.query.api.response.ExpenseDetResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ExpenseDetQueryHandlerImpl implements ExpenseDetQueryHandler {
    private final ExpenseDetRepository expenseDetRepository;

    @Override
    public Flux<ExpenseDetResponse> findAll() {
        return expenseDetRepository.findAll()
                .flatMap(expenseDet -> Mono.just(getExpenseDet(expenseDet)));
    }

    @Override
    public Mono<ExpenseDetResponse> findByCode(GetByCodeQuery query) {
        return expenseDetRepository.findByExpenseDetCode(query.code())
                .flatMap(expenseDet -> Mono.just(getExpenseDet(expenseDet)));
    }

    private ExpenseDetResponse getExpenseDet(ExpenseDet expenseDet) {
        return new ExpenseDetResponse(
                expenseDet.getExpenseDetId(),
                expenseDet.getExpenseCode(),
                expenseDet.getExpenseDetCode(),
                expenseDet.getExpenseDetName(),
                expenseDet.getAmount(),
                expenseDet.getPrice(),
                expenseDet.getQuantity(),
                expenseDet.getExpenseTypeCode(),
                expenseDet.getExpenseTypeName(),
                expenseDet.getExpenseDate(),
                expenseDet.getStatus(),
                expenseDet.getUserFullname(),
                expenseDet.getLogCreatedAt(),
                expenseDet.getLogCreatedDate(),
                expenseDet.getLogCreatedMonth(),
                expenseDet.getLogCreatedYear(),
                expenseDet.getPharmaCode(),
                expenseDet.getPharmaName()
        );
    }
}
