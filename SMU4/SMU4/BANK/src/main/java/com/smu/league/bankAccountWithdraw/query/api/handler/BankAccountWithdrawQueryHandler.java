package com.smu.league.bankAccountWithdraw.query.api.handler;

import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawAnalyseResponse;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BankAccountWithdrawQueryHandler {
    Flux<BankAccountWithdrawResponse> findAll();

    Mono<BankAccountWithdrawResponse> findByCode(GetByCodeQuery query);

    Mono<BankAccountWithdrawAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end);
}
