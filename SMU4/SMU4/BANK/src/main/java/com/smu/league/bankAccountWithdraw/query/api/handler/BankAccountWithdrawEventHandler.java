package com.smu.league.bankAccountWithdraw.query.api.handler;

import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawUpdatedCommand;
import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import reactor.core.publisher.Mono;

public interface BankAccountWithdrawEventHandler {
    Mono<BankAccountWithdraw> create(BankAccountWithdrawCreatedCommand command);

    Mono<BankAccountWithdraw> update(BankAccountWithdrawUpdatedCommand command);
}