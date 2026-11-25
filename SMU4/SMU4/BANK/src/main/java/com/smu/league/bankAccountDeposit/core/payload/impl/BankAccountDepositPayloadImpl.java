package com.smu.league.bankAccountDeposit.core.payload.impl;

import com.smu.league.bankAccountDeposit.core.payload.BankAccountDepositPayload;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositUpdatedCommand;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.feign.common.CODE;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class BankAccountDepositPayloadImpl implements BankAccountDepositPayload {
    private final BankAccountDepositRepository bankAccountDepositRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(BankAccountDepositCreatedCommand command) {
        return bankAccountDepositRepository.existsByTransactionNo(command.transactionNo());
    }

    @Override
    public Mono<Boolean> updateException(BankAccountDepositUpdatedCommand command) {
        return bankAccountDepositRepository.findByBankAccountDepositCode(command.code()).flatMap(bankAccountDeposit -> {
            if (bankAccountDeposit != null) {
                return bankAccountDepositRepository.existsByTransactionNo(command.transactionNo()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return bankAccountDepositRepository.findByTransactionNo(command.transactionNo()).flatMap(owner1 ->
                                Mono.just(!bankAccountDeposit.getBankAccountDepositCode().equals(owner1.getBankAccountDepositCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return bankAccountDepositRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("B1T1000000000");}
            return bankAccountDepositRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generateBankAccountDepositCode(last.getBankAccountDepositCode()))
                    .defaultIfEmpty("B1T1000000000");
        });
    }
}
