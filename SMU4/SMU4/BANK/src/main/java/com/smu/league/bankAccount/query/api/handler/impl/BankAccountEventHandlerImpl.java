package com.smu.league.bankAccount.query.api.handler.impl;

import com.smu.league.bankAccount.cmd.api.command.BankAccountCreatedCommand;
import com.smu.league.bankAccount.cmd.api.command.BankAccountUpdatedCommand;
import com.smu.league.bankAccount.core.model.BankAccount;
import com.smu.league.bankAccount.core.payload.BankAccountPayload;
import com.smu.league.bankAccount.query.api.handler.BankAccountEventHandler;
import com.smu.league.bankAccount.query.api.repository.BankAccountRepository;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankAccountEventHandlerImpl implements BankAccountEventHandler {
    private final BankAccountRepository bankAccountRepository;
    private final BankAccountPayload bankAccountPayload;
    private final R2dbcEntityTemplate template;

    @Override
    public Mono<BankAccount> create(BankAccountCreatedCommand command) {
        return bankAccountPayload.getCode().flatMap(code -> {
            BankAccount bankAccount = BankAccount.builder().bankAccountId(UUID.randomUUID().toString()).bankAccountCode(code).bankName(command.bankName()).accountNo(command.accountNo()).address(command.address()).ownerFullname(command.ownerFullname()).amount(command.amount()).status(STATUS.ENABLE.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();
            return template.insert(bankAccount);
        });
    }

    @Override
    public Mono<BankAccount> update(BankAccountUpdatedCommand command) {
        return bankAccountRepository.findByBankAccountCode(command.code()).flatMap(bankAccount -> {
            bankAccount.setBankName(command.name());
            bankAccount.setAccountNo(command.accountNo());
            bankAccount.setAddress(command.address());
            bankAccount.setOwnerFullname(command.ownerFullname());
            bankAccount.setAmount(command.amount());
            return bankAccountRepository.save(bankAccount);
        });
    }


    @Override
    public Mono<BankAccount> updateAmount(String accountNo, double amount) {
        return bankAccountRepository.findByAccountNo(accountNo)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Le compte bancaire '" + accountNo + "' n'existe pas."))).flatMap(bankAccount -> {
            if (!"01".equals(bankAccount.getStatus())) {
                return Mono.error(new IllegalArgumentException("Opération impossible : ce compte est inactif ou bloqué."));
            }
            if (amount <= 0) {
                return Mono.error(new IllegalArgumentException("Le montant doit être supérieur à zéro."));
            }

            if (Double.isNaN(amount) || Double.isInfinite(amount)) {
                return Mono.error(new IllegalArgumentException("Le montant fourni est invalide."));
            }

            if (amount > 1_000_000_000) {
                return Mono.error(new IllegalArgumentException("Le montant dépasse la limite autorisée."));
            }
            bankAccount.setAmount(bankAccount.getAmount() + amount);
            return bankAccountRepository.save(bankAccount).doOnSuccess(saved -> log.info("Montant mis à jour pour le compte {} : {}", saved.getBankAccountCode(), saved.getAmount())).doOnError(err -> log.error("Erreur lors de la mise à jour du montant : {}", err.getMessage()));
        });
    }
}



