package com.smu.league.settings.type.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.type.query.api.response.TypeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TypeQueryHandler {
    Flux<TypeResponse> findAll();

    Mono<TypeResponse> findByCode(GetByCodeQuery query);
}
