package com.smu.league.controls.control.query.api.handler;

import com.smu.league.controls.control.query.api.response.ControlAnalyseResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.controls.control.query.api.response.ControlResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ControlQueryHandler {
    Flux<ControlResponse> findAll();

    Mono<ControlResponse> findByCode(GetByCodeQuery query);

//    Mono<ControlAnalyseResponse> analyse(GetByAnalysisQuery query);
}
