package com.smu.league.bankAccount.core.payload.impl;

import com.smu.league.bankAccount.cmd.api.command.BankAccountCreatedCommand;
import com.smu.league.bankAccount.cmd.api.command.BankAccountUpdatedCommand;
import com.smu.league.bankAccount.core.payload.BankAccountPayload;
import com.smu.league.bankAccount.query.api.repository.BankAccountRepository;
import com.smu.league.feign.common.Code;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class BankAccountPayloadImpl implements BankAccountPayload {
    private final BankAccountRepository bankAccountRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(BankAccountCreatedCommand command) {
        return bankAccountRepository.existsByBankName(command.bankName());
    }

    @Override
    public Mono<Boolean> updateException(BankAccountUpdatedCommand command) {
        return bankAccountRepository.findByBankAccountCode(command.code()).flatMap(bankAccount -> {
            if (bankAccount != null) {
                return bankAccountRepository.existsByBankName(command.name()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return bankAccountRepository.findByBankName(command.name()).flatMap(owner1 ->
                                Mono.just(!bankAccount.getBankAccountCode().equals(owner1.getBankAccountCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return bankAccountRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("B1K1000000000");}
            return bankAccountRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateBankAccountCode(last.getBankAccountCode()))
                    .defaultIfEmpty("B1K1000000000");
        });
    }
}
