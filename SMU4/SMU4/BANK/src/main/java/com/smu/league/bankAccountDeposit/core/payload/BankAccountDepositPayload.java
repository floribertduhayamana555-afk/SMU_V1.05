package com.smu.league.bankAccountDeposit.core.payload;

import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositUpdatedCommand;
import reactor.core.publisher.Mono;

public interface BankAccountDepositPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(BankAccountDepositCreatedCommand command);

    Mono<Boolean> updateException(BankAccountDepositUpdatedCommand command);

    Mono<String> getCode();
}