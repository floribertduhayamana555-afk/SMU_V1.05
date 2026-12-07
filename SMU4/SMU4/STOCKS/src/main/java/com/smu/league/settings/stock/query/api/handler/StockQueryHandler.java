package com.smu.league.settings.stock.query.api.handler;


import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.settings.stock.query.api.response.StockAnalyseResponse;
import com.smu.league.settings.stock.query.api.response.StockResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StockQueryHandler {
    Flux<StockResponse> getAll();

    Mono<StockResponse> getByCode(GetByCodeQuery query);

    Flux<StockResponse> getByStatus(GetByStatusQuery query);

    Flux<StockResponse> getNoExpiredByCodes(GetByCodeQuery query);

    Mono<StockResponse> checkStock(GetByCodeQuery query);

    Flux<StockResponse> getExpiredByCodes(GetByCodeQuery query);

    Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query);

    Mono<StockResponse> getProductCodeAndPerishableTypeAndVillageCodeAndExpirationByCode(
            GetByProCodeAndPharmaAndExpirationQuery query);

    Mono<StockAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end);
}