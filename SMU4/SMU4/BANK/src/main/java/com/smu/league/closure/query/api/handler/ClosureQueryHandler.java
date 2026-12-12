package com.smu.league.closure.query.api.handler;

import com.smu.league.closure.query.api.response.ClosureAnalyseResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.closure.query.api.response.ClosureResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClosureQueryHandler {
    Flux<ClosureResponse> findAll();

    Mono<ClosureResponse> findByCode(GetByCodeQuery query);

    Mono<ClosureAnalyseResponse> analyse(GetByAnalysisQuery query);
}
