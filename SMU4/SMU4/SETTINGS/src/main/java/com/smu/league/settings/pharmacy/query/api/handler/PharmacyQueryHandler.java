package com.smu.league.settings.pharmacy.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.response.PharmacyResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PharmacyQueryHandler {
    Flux<PharmacyResponse> findAll();

    Mono<PharmacyResponse> findByCode(GetByCodeQuery query);
}
