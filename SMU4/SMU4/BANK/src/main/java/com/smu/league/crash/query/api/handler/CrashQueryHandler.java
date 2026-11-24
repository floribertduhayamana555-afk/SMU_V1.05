package com.smu.league.crash.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.crash.query.api.response.CrashResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CrashQueryHandler {
    Flux<CrashResponse> findAll();

    Mono<CrashResponse> findByCode(GetByCodeQuery query);
}
