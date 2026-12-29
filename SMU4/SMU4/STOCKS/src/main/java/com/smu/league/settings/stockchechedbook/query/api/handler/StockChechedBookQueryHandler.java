package com.smu.league.settings.stockchechedbook.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
import com.smu.league.settings.stockchechedbook.query.api.response.StockChechedBookResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StockChechedBookQueryHandler {
    Flux<StockChechedBookResponse> findAll();

    Mono<StockChechedBookResponse> findByCode(GetByCodeQuery query);

    Flux<StockChechedBookResponse> findByFilters(GetByDateAndUserAndPharmacyAndStatusQuery query);
}
