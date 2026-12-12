package com.smu.league.bankAccount.query.api.handler;

import com.smu.league.bankAccount.query.api.response.BankAccountResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BankAccountQueryHandler {
    Flux<BankAccountResponse> findAll();

    Mono<BankAccountResponse> findByCode(GetByCodeQuery query);

}
