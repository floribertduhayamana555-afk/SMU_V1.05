package com.smu.league.settings.family.query.api.handler;

//import com.smu.league.feign.query.feign.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.family.query.api.response.FamilyResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FamilyQueryHandler {
    Flux<FamilyResponse> findAll();

    Mono<FamilyResponse> findByCode(GetByCodeQuery query);
}
