package com.smu.league.bankAccount.query.api.handler.impl;

import com.smu.league.bankAccount.cmd.api.command.BankAccountCreatedCommand;
import com.smu.league.bankAccount.cmd.api.command.BankAccountUpdatedCommand;
import com.smu.league.bankAccount.core.model.BankAccount;
import com.smu.league.bankAccount.core.payload.BankAccountPayload;
import com.smu.league.bankAccount.query.api.handler.BankAccountEventHandler;
import com.smu.league.bankAccount.query.api.repository.BankAccountRepository;
import com.smu.league.feign.common.LogCreated;
import com.smu.league.feign.common.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BankAccountEventHandlerImpl implements BankAccountEventHandler {
    private final BankAccountRepository bankAccountRepository;
    private final BankAccountPayload bankAccountPayload;
    private final R2dbcEntityTemplate template;

    @Override
    public Mono<BankAccount> create(BankAccountCreatedCommand command) {
        return bankAccountPayload.getCode().flatMap(code -> {
            BankAccount bankAccount = BankAccount.builder()
                    .bankAccountId(UUID.randomUUID().toString())
                    .bankAccountCode(code)
                    .bankName(command.bankName())
                    .accountNo(command.accountNo())
                    .address(command.address())
                    .ownerFullname(command.ownerFullname())
                    .amount(command.amount())
                    .status(Status.ENABLE.getCode())
                    .logCreatedAt(LogCreated.AT())
                    .logCreatedDate(LogCreated.DATE())
                    .logCreatedMonth(LogCreated.MONTH())
                    .logCreatedYear(LogCreated.YEAR())
                    .build();
            return template.insert(bankAccount);
        });
    }

    @Override
    public Mono<BankAccount> update(BankAccountUpdatedCommand command) {
        return bankAccountRepository.findByBankAccountCode(command.code())
                .flatMap(bankAccount -> {
                    bankAccount.setBankName(command.name());
                    bankAccount.setAccountNo(command.accountNo());
                    bankAccount.setAddress(command.address());
                    bankAccount.setOwnerFullname(command.ownerFullname());
                    bankAccount.setAmount(command.amount());
                    return bankAccountRepository.save(bankAccount);
                });
    }
}



