package com.smu.league.expenseDet.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expenseDet.query.api.response.ExpenseDetResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ExpenseDetQueryHandler {
    Flux<ExpenseDetResponse> findAll();

    Mono<ExpenseDetResponse> findByCode(GetByCodeQuery query);
}
