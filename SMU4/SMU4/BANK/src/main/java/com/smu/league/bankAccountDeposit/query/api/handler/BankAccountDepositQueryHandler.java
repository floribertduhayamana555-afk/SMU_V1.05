package com.smu.league.bankAccountDeposit.query.api.handler;

import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositAnalyseResponse;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BankAccountDepositQueryHandler {
    Flux<BankAccountDepositResponse> findAll();

    Mono<BankAccountDepositResponse> findByCode(GetByCodeQuery query);

    Mono<BankAccountDepositAnalyseResponse> analyse(GetByAnalysisQuery query);
}
