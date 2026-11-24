package com.smu.league.bankAccount.core.payload;

import com.smu.league.bankAccount.cmd.api.command.BankAccountCreatedCommand;
import com.smu.league.bankAccount.cmd.api.command.BankAccountUpdatedCommand;
import reactor.core.publisher.Mono;

public interface BankAccountPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(BankAccountCreatedCommand command);

    Mono<Boolean> updateException(BankAccountUpdatedCommand command);

    Mono<String> getCode();
}