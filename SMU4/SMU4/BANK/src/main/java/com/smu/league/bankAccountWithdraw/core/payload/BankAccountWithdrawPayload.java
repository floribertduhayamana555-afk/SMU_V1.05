package com.smu.league.bankAccountWithdraw.core.payload;

import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawUpdatedCommand;
import reactor.core.publisher.Mono;

public interface BankAccountWithdrawPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(BankAccountWithdrawCreatedCommand command);

    Mono<Boolean> updateException(BankAccountWithdrawUpdatedCommand command);

    Mono<String> getCode();
}