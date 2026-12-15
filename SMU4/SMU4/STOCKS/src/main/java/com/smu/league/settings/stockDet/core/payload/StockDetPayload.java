package com.smu.league.settings.stockDet.core.payload;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.smu.league.feign.query.query.GetByProCodeAndPerisahableQuery;
import com.smu.league.feign.query.query.GetValidByProductFromStockQuery;

public interface StockDetPayload {
    Mono<String> generateCode();
    Flux<Boolean> verifyValidProductFromStock(GetValidByProductFromStockQuery query);

    Mono<Boolean> existsByProductCodeAndPerishableType(GetByProCodeAndPerisahableQuery query);

    Mono<Void> deductStockFefo(String productCode, String villageCode, double qtyToDeduct);

    Mono<Void> restoreStock(String productCode, String villageCode, double qtyToRestore);
}
