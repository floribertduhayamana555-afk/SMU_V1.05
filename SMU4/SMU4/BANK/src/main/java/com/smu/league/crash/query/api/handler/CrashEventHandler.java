package com.smu.league.crash.query.api.handler;

import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import reactor.core.publisher.Mono;

public interface CrashEventHandler {
    Mono<?> create(CrashCreatedCommand command);


    Mono<Crash> close(CrashClosedCommand command);

    Mono<Crash> withdrawInCrash(BankAccountWithdrawCreatedCommand command);

    Mono<Crash> depositInCrash(BankAccountWithdrawCreatedCommand command);

    Mono<Crash> deposit(BankAccountDepositCreatedCommand command);

    Mono<Crash> withdraw(BankAccountWithdrawCreatedCommand command);
}
