package com.smu.league.purchase.purchaseinvoice.query.api.handler;

import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseAnalyseResponse;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PurchaseQueryHandler {

    Flux<PurchaseResponse> getAll();

    Mono<PurchaseResponse> getByCode(GetByCodeQuery query);

    Flux<PurchaseResponse> getByStatus(com.smu.league.feign.query.query.GetByStatusQuery query);

    PurchaseResponse toResponse(Purchase e);

    Mono<PurchaseAnalyseResponse> analyse(GetByAnalysisQuery query);
}