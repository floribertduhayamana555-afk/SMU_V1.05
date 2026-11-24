package com.smu.league.expense.core.payload;

import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expense.cmd.api.command.ExpenseUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ExpensePayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(ExpenseCreatedCommand command);

    Mono<Boolean> updateException(ExpenseUpdatedCommand command);

    Mono<String> getCode();
}
