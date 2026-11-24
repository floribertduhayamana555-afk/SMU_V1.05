package com.smu.league.obr.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.obr.query.api.response.ObrResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ObrQueryHandler {
    Flux<ObrResponse> findAll();

    Mono<ObrResponse> findByCode(GetByCodeQuery query);
}
