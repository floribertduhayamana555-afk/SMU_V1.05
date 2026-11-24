package com.smu.league.purchase.purchaseinvoicedet.query.api.handler;


import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.purchase.purchaseinvoicedet.query.api.response.PurchaseDetResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PurchaseDetQueryHandler {
    Flux<PurchaseDetResponse> getAll();

    Mono<PurchaseDetResponse> getByCode(GetByCodeQuery query);

    Flux<PurchaseDetResponse> getByStatus(GetByStatusQuery query);
}