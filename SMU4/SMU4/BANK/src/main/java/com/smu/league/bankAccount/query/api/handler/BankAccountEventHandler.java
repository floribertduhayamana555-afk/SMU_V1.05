package com.smu.league.bankAccount.query.api.handler;

import com.smu.league.bankAccount.cmd.api.command.BankAccountCreatedCommand;
import com.smu.league.bankAccount.cmd.api.command.BankAccountUpdatedCommand;
import com.smu.league.bankAccount.core.model.BankAccount;
import reactor.core.publisher.Mono;

public interface BankAccountEventHandler {
    Mono<BankAccount> create(BankAccountCreatedCommand command);

    Mono<BankAccount> update(BankAccountUpdatedCommand command);

    Mono<BankAccount> updateAmount(String accountNo, double amount);
}