package com.smu.league.expenseDet.query.api.handler;

import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetCreatedCommand;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetUpdatedCommand;
import com.smu.league.expenseDet.core.model.ExpenseDet;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface ExpenseDetEventHandler {
    Mono<ResponseEntity<Void>> create(ExpenseCreatedCommand command);
    Mono<ExpenseDet> update(ExpenseDetUpdatedCommand command);
}