package com.smu.league.settings.stockDet.query.api.handler;


import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.settings.stockDet.query.api.response.StockDetAnalyseResponse;
import com.smu.league.settings.stockDet.query.api.response.StockDetResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StockDetQueryHandler {
    Flux<StockDetResponse> getAll();

    Mono<StockDetResponse> getByCode(GetByCodeQuery query);

    Flux<StockDetResponse> getByStatus(GetByStatusQuery query);

    Flux<StockDetResponse> getNoExpiredByCodes(GetByCodeQuery query);

    Mono<StockDetResponse> checkStock(GetByCodeQuery query);

    Flux<StockDetResponse> getExpiredByCodes(GetByCodeQuery query);

    Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query);

    Mono<StockDetAnalyseResponse> analyse(GetByAnalysisQuery query);
}