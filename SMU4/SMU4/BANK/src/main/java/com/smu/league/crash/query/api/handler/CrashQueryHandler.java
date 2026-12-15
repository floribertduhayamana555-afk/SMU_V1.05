package com.smu.league.crash.query.api.handler;

import com.smu.league.crash.query.api.response.CrashAnalyseResponse;
import com.smu.league.crash.query.api.response.CrashSumByStatusResponse;
import com.smu.league.feign.query.query.CrashSumQuery;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
import com.smu.league.crash.query.api.response.CrashResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CrashQueryHandler {
    Flux<CrashResponse> findAll();

    Flux<CrashResponse> findByClose(GetByDateAndUserAndPharmacyAndStatusQuery query);

    Mono<CrashResponse> findByCode(GetByCodeQuery query);

    Mono<CrashSumByStatusResponse> getSumByStatus(CrashSumQuery filter);

    Mono<CrashAnalyseResponse> analyse(GetByAnalysisQuery query);
}
