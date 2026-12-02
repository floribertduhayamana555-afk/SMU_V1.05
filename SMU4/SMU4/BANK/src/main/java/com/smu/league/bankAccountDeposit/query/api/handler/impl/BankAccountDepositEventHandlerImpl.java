package com.smu.league.bankAccountDeposit.query.api.handler.impl;

import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositUpdatedCommand;
import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import com.smu.league.bankAccountDeposit.core.payload.BankAccountDepositPayload;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositEventHandler;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BankAccountDepositEventHandlerImpl implements BankAccountDepositEventHandler {
    private final BankAccountDepositRepository bankAccountDepositRepository;
    private final BankAccountDepositPayload bankAccountDepositPayload;
    private final R2dbcEntityTemplate template;
    private final CrashEventHandler crashEventHandler;



    @Override
    public Mono<BankAccountDeposit> update(BankAccountDepositUpdatedCommand command) {
        return bankAccountDepositRepository.findByBankAccountDepositCode(command.code())
                .flatMap(bankAccountDeposit -> {
                    bankAccountDeposit.setTransactionNo(command.transactionNo());
                    return bankAccountDepositRepository.save(bankAccountDeposit);
                });
    }
}



