package com.smu.league.settings.unit.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.unit.query.api.response.UnitResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UnitQueryHandler {
    Flux<UnitResponse> findAll();

    Mono<UnitResponse> findByCode(GetByCodeQuery query);
}
