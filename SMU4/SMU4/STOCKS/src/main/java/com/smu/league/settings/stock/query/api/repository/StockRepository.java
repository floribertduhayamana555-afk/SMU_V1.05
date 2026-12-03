package com.smu.league.settings.stock.query.api.repository;

import com.smu.league.settings.stock.core.model.Stock;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface StockRepository extends R2dbcRepository<Stock, String> {
    Mono<Boolean> existsByProductCodeAndPharmaCodeAndStatusAndQtyGreaterThan(String productCode, String pharmaCode, String status, double qty);

    @Query("SELECT * FROM stocks ORDER BY stock_code DESC")
    Flux<Stock> findByCodeDesc();
    Flux<Stock> findTopByOrderByStockCodeDesc();

    Mono<Stock> findByStockCode(String stockCode);

    Flux<Stock> findByStatus(String status);

    Mono<Boolean> existsByProductCodeAndPharmaCodeAndExpiration(String productCode, String pharmaCode, String expiration);

    Mono<Stock> findByProductCodeAndPharmaCodeAndExpiration(String productCode, String pharmaCode, String expiration);

    Mono<Boolean> existsByProductCode(String productCode, String perishableType);

    Flux<Stock> findByProductCodeAndPharmaCode(String productCode, String pharmaCode);


    Flux<Stock> findByProductCodeAndPharmaCodeAndStatus(String productCode, String pharmaCode, String status);


    Flux<Stock> findByPharmaCodeAndExpirationLessThanEqual(String pharmaCode, String expiration);

    Flux<Stock> findByPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(String pharmaCode, String expiration, double qty);

    Flux<Stock> findByProductCodeAndStatusAndExpirationGreaterThanEqual(String pharmaCode, String status, String expiration);


    Flux<Stock> findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual(
            String pharmaCode,String productCode, String status, String expiration
    );


    Flux<Stock> findByPharmaCodeAndProductCodeAndStatusAndExpirationLessThanEqual(
            String pharmaCode,String productCode, String status, String expiration
    );




}
