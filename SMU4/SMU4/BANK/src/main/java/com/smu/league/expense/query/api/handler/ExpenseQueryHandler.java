package com.smu.league.expense.query.api.handler;

import com.smu.league.expense.query.api.response.ExpenseAnalyseResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expense.query.api.response.ExpenseResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ExpenseQueryHandler {
    Flux<ExpenseResponse> findAll();

    Mono<ExpenseResponse> findByCode(GetByCodeQuery query);

    Mono<ExpenseAnalyseResponse> analyse(GetByAnalysisQuery query);
}
