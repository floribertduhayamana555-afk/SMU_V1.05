package com.smu.league.expenseDet.core.payload;

import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetCreatedCommand;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ExpenseDetPayload {
    void regexpCode(String textCode);

    Mono<Boolean> updateException(ExpenseDetUpdatedCommand command);

    Mono<String> getCode();
}
