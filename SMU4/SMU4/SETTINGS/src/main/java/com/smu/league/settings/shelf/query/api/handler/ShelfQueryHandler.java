package com.smu.league.settings.shelf.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.shelf.query.api.response.ShelfResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ShelfQueryHandler {
    Flux<ShelfResponse> findAll();

    Mono<ShelfResponse> findByCode(GetByCodeQuery query);
}
