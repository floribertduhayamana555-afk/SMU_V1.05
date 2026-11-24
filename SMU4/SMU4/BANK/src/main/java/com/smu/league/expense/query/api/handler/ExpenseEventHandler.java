package com.smu.league.expense.query.api.handler;

import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expense.cmd.api.command.ExpenseUpdatedCommand;
import com.smu.league.expense.core.model.Expense;
import reactor.core.publisher.Mono;

public interface ExpenseEventHandler {

    Mono<Expense> update(ExpenseUpdatedCommand command);
}
