package com.smu.league.expense.query.api.handler.impl;

import com.smu.league.feign.common.LogCreated;
import com.smu.league.feign.common.Status;
import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expense.cmd.api.command.ExpenseUpdatedCommand;
import com.smu.league.expense.core.model.Expense;
import com.smu.league.expense.core.payload.ExpensePayload;
import com.smu.league.expense.query.api.handler.ExpenseEventHandler;
import com.smu.league.expense.query.api.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpenseEventHandlerImpl implements ExpenseEventHandler {
    private final ExpenseRepository expenseRepository;
    private final ExpensePayload expensePayload;
    private final R2dbcEntityTemplate template;



    @Override
    public Mono<Expense> update(ExpenseUpdatedCommand command) {
        return expenseRepository.findByExpenseCode(command.code())
                .flatMap(expense -> {
                    expense.setAmount(command.amount());
                    expense.setUserFullname(command.userFullname());
                    expense.setExpenseDate(command.expenseDate());
                    return expenseRepository.save(expense);
                });
    }
}
