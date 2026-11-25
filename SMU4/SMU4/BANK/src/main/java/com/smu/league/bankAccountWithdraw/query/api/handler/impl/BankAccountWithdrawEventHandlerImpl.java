package com.smu.league.bankAccountWithdraw.query.api.handler.impl;

import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawUpdatedCommand;
import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import com.smu.league.bankAccountWithdraw.core.payload.BankAccountWithdrawPayload;
import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawEventHandler;
import com.smu.league.bankAccountWithdraw.query.api.repository.BankAccountWithdrawRepository;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BankAccountWithdrawEventHandlerImpl implements BankAccountWithdrawEventHandler {
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;
    private final BankAccountWithdrawPayload bankAccountWithdrawPayload;
    private final R2dbcEntityTemplate template;

    @Override
    public Mono<BankAccountWithdraw> create(BankAccountWithdrawCreatedCommand command) {
        return bankAccountWithdrawPayload.getCode().flatMap(code -> {
            BankAccountWithdraw bankAccountWithdraw = BankAccountWithdraw.builder()
                    .bankAccountWithdrawId(UUID.randomUUID().toString())
                    .bankAccountWithdrawCode(code)
                    .motif(command.motif())
                    .accountNo(command.accountNo())
                    .ownerFullname(command.ownerFullname())
                    .amount(command.amount())
                    .username(command.username())
                    .issuedAt(command.issued())
                    .transactionNo(command.transactionNo())
                    .status(STATUS.ENABLE.getCode())
                    .logCreatedAt(LOGCREATED.AT())
                    .logCreatedDate(LOGCREATED.DATE())
                    .logCreatedMonth(LOGCREATED.MONTH())
                    .logCreatedYear(LOGCREATED.YEAR())
                    .build();
            return template.insert(bankAccountWithdraw);
        });
    }

    @Override
    public Mono<BankAccountWithdraw> update(BankAccountWithdrawUpdatedCommand command) {
        return bankAccountWithdrawRepository.findByBankAccountWithdrawCode(command.code())
                .flatMap(bankAccountWithdraw -> {
                    bankAccountWithdraw.setMotif(command.motif());
                    bankAccountWithdraw.setTransactionNo(command.transactionNo());
                    return bankAccountWithdrawRepository.save(bankAccountWithdraw);
                });
    }
}



