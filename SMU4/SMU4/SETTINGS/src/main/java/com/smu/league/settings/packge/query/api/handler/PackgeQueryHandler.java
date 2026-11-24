package com.smu.league.settings.packge.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.packge.query.api.response.PackgeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PackgeQueryHandler {
    Flux<PackgeResponse> findAll();

    Mono<PackgeResponse> findByCode(GetByCodeQuery query);
}
