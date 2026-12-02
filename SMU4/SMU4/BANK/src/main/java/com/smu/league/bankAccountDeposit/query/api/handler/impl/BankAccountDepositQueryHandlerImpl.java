package com.smu.league.bankAccountDeposit.query.api.handler.impl;

import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositQueryHandler;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class BankAccountDepositQueryHandlerImpl implements BankAccountDepositQueryHandler {
    private final BankAccountDepositRepository bankAccountDepositRepository;

    @Override
    public Flux<BankAccountDepositResponse> findAll() {
        return bankAccountDepositRepository.findAll()
                .flatMap(bankAccountDeposit -> Mono.just(getBankAccountDeposit(bankAccountDeposit)));
    }

    @Override
    public Mono<BankAccountDepositResponse> findByCode(GetByCodeQuery query) {
        return bankAccountDepositRepository.findByBankAccountDepositCode(query.code())
                .flatMap(bankAccountDeposit -> Mono.just(getBankAccountDeposit(bankAccountDeposit)));
    }

    private BankAccountDepositResponse getBankAccountDeposit(BankAccountDeposit bankAccountDeposit) {
        return new BankAccountDepositResponse(
                bankAccountDeposit.getBankAccountDepositId(),
                bankAccountDeposit.getBankAccountDepositCode(),
                bankAccountDeposit.getMotif(),
                bankAccountDeposit.getAccountNo(),
                bankAccountDeposit.getOwnerFullname(),
                bankAccountDeposit.getAmount(),
                bankAccountDeposit.getUsername(),
                bankAccountDeposit.getTransactionNo(),
                bankAccountDeposit.getIssuedAt(),
                bankAccountDeposit.getStatus(),
                bankAccountDeposit.getPharmacyCode(),
                bankAccountDeposit.getPharmacyName(),
                bankAccountDeposit.getLogCreatedAt(),
                bankAccountDeposit.getLogCreatedDate(),
                bankAccountDeposit.getLogCreatedMonth(),
                bankAccountDeposit.getLogCreatedYear());
    }
}



