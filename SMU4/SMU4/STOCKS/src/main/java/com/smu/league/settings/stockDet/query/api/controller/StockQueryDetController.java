package com.smu.league.settings.stockDet.query.api.controller;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.settings.stockDet.query.api.dto.AllLookupStockDetResponse;
import com.smu.league.settings.stockDet.query.api.dto.LookupStockDetResponse;
import com.smu.league.settings.stockDet.query.api.handler.StockDetQueryHandler;
import com.smu.league.settings.stockDet.query.api.response.StockDetAnalyseResponse;
import com.smu.league.settings.stockDet.query.api.response.StockDetResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Comparator;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/stocks/det/stock/lookup")
@Tag(name = "Stock", description = "Stock Query Endpoints")
public class StockQueryDetController {
    private final StockDetQueryHandler handler;
    @Operation(summary = "Get all Stock")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockDetResponse>> getAll() {
        return handler.getAll().sort(Comparator.comparing(StockDetResponse::createdDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed()).collectList().map(list -> new AllLookupStockDetResponse(true, list)).map(ResponseEntity::ok);
    }

    @Operation(summary = "Get Stock by code")
    @PostMapping(path = "/get-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupStockDetResponse>> getByCode(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getByCode(query).map(e -> ResponseEntity.ok(new LookupStockDetResponse(true, e))).defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new LookupStockDetResponse(false, null)));
    }

    @Operation(summary = "Get Stock by status")
    @PostMapping(path = "/get-by-status", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockDetResponse>> getByStatus(@Valid @RequestBody GetByStatusQuery query) {
        return handler.getByStatus(query).collectList().map(list -> new AllLookupStockDetResponse(true, list)).map(ResponseEntity::ok);
    }
    @Operation(summary = "Get Stock  expired by codes")
    @PostMapping(path = "/get-expred-by-codes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockDetResponse>> getExpiredByCodes(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getExpiredByCodes(query).collectList().map(list -> new AllLookupStockDetResponse(true, list)).map(ResponseEntity::ok);
    }


    @Operation(summary = "Get Stock  expired by codes")
    @PostMapping(path = "/get-no-expred-by-codes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockDetResponse>> getNoExpiredByCodes(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getNoExpiredByCodes(query).collectList().map(list -> new AllLookupStockDetResponse(true, list)).map(ResponseEntity::ok);
    }
    @Operation(summary = "Verify product existence")
    @PostMapping(path = "/verify-product-existance", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Boolean>> verifyProductExistance(@Valid @RequestBody GetByProCodeAndPharmaAndExpirationQuery query) {
        return handler.verifyProductExistance(query).map(ResponseEntity::ok);
    }


    @Operation(summary = "Get Stock by code")
    @PostMapping(path = "/check-stock", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupStockDetResponse>> checkStock(@Valid @RequestBody GetByCodeQuery query) {
        return handler.checkStock(query).map(e -> ResponseEntity.ok(new LookupStockDetResponse(true, e))).defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new LookupStockDetResponse(false, null)));
    }




    @Operation(summary = "Analyse du stock")
    @PutMapping(path = "/analyse", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<StockDetAnalyseResponse>> analyse(@Valid @RequestBody GetByAnalysisQuery query) {
        return handler.analyse(query)
                .map(ResponseEntity::ok);
    }


}
