package com.smu.league.bankAccount.query.api.handler.impl;

import com.smu.league.bankAccount.core.model.BankAccount;
import com.smu.league.bankAccount.query.api.handler.BankAccountQueryHandler;
import com.smu.league.bankAccount.query.api.repository.BankAccountRepository;
import com.smu.league.bankAccount.query.api.response.BankAccountResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@AllArgsConstructor
public class BankAccountQueryHandlerImpl implements BankAccountQueryHandler {
    private final BankAccountRepository bankAccountRepository;

    @Override
    public Flux<BankAccountResponse> findAll() {
        return bankAccountRepository.findAll()
                .flatMap(bankAccount -> Mono.just(getBankAccount(bankAccount)));
    }

    @Override
    public Mono<BankAccountResponse> findByCode(GetByCodeQuery query) {
        return bankAccountRepository.findByBankAccountCode(query.code())
                .flatMap(bankAccount -> Mono.just(getBankAccount(bankAccount)));
    }


    private BankAccountResponse getBankAccount(BankAccount bankAccount) {
        return new BankAccountResponse(
                bankAccount.getBankAccountId(),
                bankAccount.getBankName(),
                bankAccount.getAccountNo(),
                bankAccount.getAddress(),
                bankAccount.getOwnerFullname(),
                bankAccount.getAmount(),
                bankAccount.getStatus(),
                bankAccount.getLogCreatedAt(),
                bankAccount.getLogCreatedDate(),
                bankAccount.getLogCreatedMonth(),
                bankAccount.getLogCreatedYear());
    }
}



