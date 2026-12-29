package com.smu.league.settings.stock.query.api.handler;


import com.smu.league.feign.query.query.*;
import com.smu.league.settings.stock.query.api.dto.ShelfLotsResponse;
import com.smu.league.settings.stock.query.api.response.StockAnalyseResponse;
import com.smu.league.settings.stock.query.api.response.StockResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StockQueryHandler {
    Flux<StockResponse> getAll();

    Mono<StockResponse> getByCode(GetByCodeQuery query);

    Flux<StockResponse> getByStatus(GetByStatusQuery query);

    Flux<StockResponse> getNoExpiredByCodes(GetByCodeQuery query);

    Mono<StockResponse> getNoExpiredByShelf(GetByShelfAndPharmaQuery query);


    Flux<StockResponse> getExpiredByShelf(GetByShelfAndPharmaQuery query);

    Flux<StockResponse> getExpiredByLot(GetByShelfAndPharmaAndLotQuery query);

    Flux<StockResponse> getNoExpiredByLot(GetByShelfAndPharmaAndLotQuery query);

    Mono<StockResponse> checkStock(GetByCodeQuery query);

    Flux<StockResponse> getExpiredByCodes(GetByCodeQuery query);

    Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query);

    Mono<StockAnalyseResponse> analyse(GetByAnalysisQuery query);

    Flux<ShelfLotsResponse> getShelfsWithLots(String pharmaCode, String status);
}