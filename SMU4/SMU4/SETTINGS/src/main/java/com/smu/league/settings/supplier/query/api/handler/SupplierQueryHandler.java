package com.smu.league.settings.supplier.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.supplier.query.api.response.SupplierResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface SupplierQueryHandler {
    Flux<SupplierResponse> findAll();

    Mono<SupplierResponse> findByCode(GetByCodeQuery query);
}
