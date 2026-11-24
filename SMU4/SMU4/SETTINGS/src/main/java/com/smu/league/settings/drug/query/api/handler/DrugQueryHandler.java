package com.smu.league.settings.drug.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.drug.query.api.response.DrugResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface DrugQueryHandler {
    Flux<DrugResponse> findAll();

    Mono<DrugResponse> findByCode(GetByCodeQuery query);
}
