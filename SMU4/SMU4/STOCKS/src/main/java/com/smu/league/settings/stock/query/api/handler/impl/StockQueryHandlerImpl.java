package com.smu.league.settings.stock.query.api.handler.impl;

import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;

import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.settings.stock.core.model.Stock;
import com.smu.league.settings.stock.query.api.handler.StockQueryHandler;
import com.smu.league.settings.stock.query.api.repository.StockRepository;
import com.smu.league.settings.stock.query.api.response.StockAnalyseResponse;
import com.smu.league.settings.stock.query.api.response.StockResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class StockQueryHandlerImpl implements StockQueryHandler {

    private final StockRepository stockRepository;

    @Override
    public Flux<StockResponse> getAll() {
        return stockRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<StockResponse> getByCode(GetByCodeQuery query) {
        return stockRepository.findByStockCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<StockResponse> getByStatus(GetByStatusQuery query) {
        return stockRepository.findByStatus(query.status()).map(this::toResponse);
    }

    @Override
    public Flux<StockResponse> getNoExpiredByCodes(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(query.code(), today, 0).map(this::toResponse);
    }
    // handler pour le controller
    @Override
    public Mono<StockResponse> checkStock(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository
                .findByProductCodeAndStatusAndExpirationGreaterThanEqual(
                        query.code(),
                        STATUS.ENABLE.getCode(),
                        today)
                .next()
                .map(this::toResponse);
    }


    @Override
    public Flux<StockResponse> getExpiredByCodes(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByPharmaCodeAndExpirationLessThanEqual(query.code(), today)
                .filter(stock -> stock.getExpiration() != null )
                .map(this::toResponse);
    }



    @Override
    public Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query) {
        return stockRepository.existsByProductCodeAndPharmaCodeAndExpiration(
                query.productCode(),query.pharmaCode(), query.expiration());
    }







    @Override
    public Mono<StockResponse> getProductCodeAndPerishableTypeAndVillageCodeAndExpirationByCode(
            GetByProCodeAndPharmaAndExpirationQuery query) {
        return stockRepository.findByProductCodeAndPharmaCodeAndExpiration(
                query.productCode(), query.pharmaCode(), query.expiration()
        ).map(this::toResponse);
    }

    @Override
    public Mono<StockAnalyseResponse> analyse(String status, String username, String pharmacyCode, String start, String end) {
        // TODO: Implement business logic for stock analysis
        return Mono.just(new StockAnalyseResponse(
            new StockAnalyseResponse.GlobalKpi("0", 0.0, 0.0, 0.0, 0.0, 0.0),
            java.util.List.of(),
            java.util.List.of(),
            java.util.List.of(),
            java.util.List.of(),
            java.util.List.of(),
            new StockAnalyseResponse.Period(start, end, "0")
        ));
    }





    private StockResponse toResponse(Stock e) {
        return new StockResponse(e.getStockId(), e.getStockCode(), e.getProductCode(), e.getProductName(),
                (e.getQty()), (e.getAmount()),
                e.getRecordDate(),
                e.getPharmaCode(), e.getPharmaName(),
                e.getExpiration(), e.getStatus(), e.getCreatedDate(),
                e.getCreatedAt(), e.getCreatedMonth(), e.getCreatedYear());
    }

}
