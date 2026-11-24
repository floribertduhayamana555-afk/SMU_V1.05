package com.smu.league.bankAccountWithdraw.core.payload.impl;

import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawUpdatedCommand;
import com.smu.league.bankAccountWithdraw.core.payload.BankAccountWithdrawPayload;
import com.smu.league.bankAccountWithdraw.query.api.repository.BankAccountWithdrawRepository;
import com.smu.league.feign.common.Code;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class BankAccountWithdrawPayloadImpl implements BankAccountWithdrawPayload {
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(BankAccountWithdrawCreatedCommand command) {
        return bankAccountWithdrawRepository.existsByTransactionNo(command.transactionNo());
    }

    @Override
    public Mono<Boolean> updateException(BankAccountWithdrawUpdatedCommand command) {
        return bankAccountWithdrawRepository.findByBankAccountWithdrawCode(command.code()).flatMap(bankAccountWithdraw -> {
            if (bankAccountWithdraw != null) {
                return bankAccountWithdrawRepository.existsByTransactionNo(command.transactionNo()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return bankAccountWithdrawRepository.findByTransactionNo(command.transactionNo()).flatMap(owner1 ->
                                Mono.just(!bankAccountWithdraw.getBankAccountWithdrawCode().equals(owner1.getBankAccountWithdrawCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return bankAccountWithdrawRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("B1W1000000000");}
                return bankAccountWithdrawRepository.findByCodeDesc()
                        .next()
                        .map(last -> Code.generateBankAccountWithdrawCode(last.getBankAccountWithdrawCode()))
                        .defaultIfEmpty("B1W1000000000");
            });
        }
}
