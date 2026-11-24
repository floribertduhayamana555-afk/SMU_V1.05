package com.smu.league.bankAccountDeposit.query.api.handler;

import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositUpdatedCommand;
import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import reactor.core.publisher.Mono;

public interface BankAccountDepositEventHandler {
    Mono<BankAccountDeposit> create(BankAccountDepositCreatedCommand command);

    Mono<BankAccountDeposit> update(BankAccountDepositUpdatedCommand command);
}