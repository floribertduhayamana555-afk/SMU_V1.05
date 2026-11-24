package com.smu.league.bankAccountDeposit.query.api.handler.impl;

import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositUpdatedCommand;
import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import com.smu.league.bankAccountDeposit.core.payload.BankAccountDepositPayload;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositEventHandler;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.feign.common.LogCreated;
import com.smu.league.feign.common.Status;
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

    @Override
    public Mono<BankAccountDeposit> create(BankAccountDepositCreatedCommand command) {
        return bankAccountDepositPayload.getCode().flatMap(code -> {
            BankAccountDeposit bankAccountDeposit = BankAccountDeposit.builder()
                    .bankAccountDepositId(UUID.randomUUID().toString())
                    .bankAccountDepositCode(code)
                    .motif(command.motif())
                    .accountNo(command.accountNo())
                    .ownerFullname(command.ownerFullname())
                    .amount(command.amount())
                    .username(command.username())
                    .issuedAt(command.issuedAt())
                    .transactionNo(command.transactionNo())
                    .status(Status.ENABLE.getCode())
                    .logCreatedAt(LogCreated.AT())
                    .logCreatedDate(LogCreated.DATE())
                    .logCreatedMonth(LogCreated.MONTH())
                    .logCreatedYear(LogCreated.YEAR())
                    .build();
            return template.insert(bankAccountDeposit);
        });
    }

    @Override
    public Mono<BankAccountDeposit> update(BankAccountDepositUpdatedCommand command) {
        return bankAccountDepositRepository.findByBankAccountDepositCode(command.code())
                .flatMap(bankAccountDeposit -> {
                    bankAccountDeposit.setMotif(command.motif());
                    bankAccountDeposit.setTransactionNo(command.transactionNo());
                    return bankAccountDepositRepository.save(bankAccountDeposit);
                });
    }
}



