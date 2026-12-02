package com.smu.league.bankAccountWithdraw.query.api.handler.impl;

import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawQueryHandler;
import com.smu.league.bankAccountWithdraw.query.api.repository.BankAccountWithdrawRepository;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class BankAccountWithdrawQueryHandlerImpl implements BankAccountWithdrawQueryHandler {
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;

    @Override
    public Flux<BankAccountWithdrawResponse> findAll() {
        return bankAccountWithdrawRepository.findAll()
                .flatMap(bankAccountWithdraw -> Mono.just(getBankAccountWithdraw(bankAccountWithdraw)));
    }

    @Override
    public Mono<BankAccountWithdrawResponse> findByCode(GetByCodeQuery query) {
        return bankAccountWithdrawRepository.findByBankAccountWithdrawCode(query.code())
                .flatMap(bankAccountWithdraw -> Mono.just(getBankAccountWithdraw(bankAccountWithdraw)));
    }

    private BankAccountWithdrawResponse getBankAccountWithdraw(BankAccountWithdraw bankAccountWithdraw) {
        return new BankAccountWithdrawResponse(
                bankAccountWithdraw.getBankAccountWithdrawId(),
                bankAccountWithdraw.getBankAccountWithdrawCode(),
                bankAccountWithdraw.getMotif(),
                bankAccountWithdraw.getAccountNo(),
                bankAccountWithdraw.getOwnerFullname(),
                bankAccountWithdraw.getAmount(),
                bankAccountWithdraw.getUsername(),
                bankAccountWithdraw.getTransactionNo(),
                bankAccountWithdraw.getIssuedAt(),
                bankAccountWithdraw.getStatus(),
                bankAccountWithdraw.getPharmacyCode(),
                bankAccountWithdraw.getPharmacyName(),
                bankAccountWithdraw.getLogCreatedAt(),
                bankAccountWithdraw.getLogCreatedDate(),
                bankAccountWithdraw.getLogCreatedMonth(),
                bankAccountWithdraw.getLogCreatedYear());
    }
}



