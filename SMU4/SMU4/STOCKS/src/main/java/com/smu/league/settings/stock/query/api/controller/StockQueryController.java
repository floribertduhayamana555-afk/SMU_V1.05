package com.smu.league.settings.stock.query.api.controller;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.settings.stock.query.api.dto.AllLookupStockResponse;
import com.smu.league.settings.stock.query.api.dto.LookupCheckStockResponse;
import com.smu.league.settings.stock.query.api.dto.LookupStockResponse;
import com.smu.league.settings.stock.query.api.handler.StockQueryHandler;
import com.smu.league.settings.stock.query.api.response.StockAnalyseResponse;
import com.smu.league.settings.stock.query.api.response.StockResponse;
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
@RequestMapping(path = "api/v1/smu/league/stocks/stock/lookup")
@Tag(name = "Stock", description = "Stock Query Endpoints")
public class StockQueryController {
    private final StockQueryHandler handler;
    @Operation(summary = "Get all Stock")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getAll() {
        return handler.getAll().sort(Comparator.comparing(StockResponse::createdDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed()).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }

    @Operation(summary = "Get Stock by code")
    @PostMapping(path = "/get-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupStockResponse>> getByCode(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getByCode(query).map(e -> ResponseEntity.ok(new LookupStockResponse(true, e))).defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new LookupStockResponse(false, null)));
    }

    @Operation(summary = "Get Stock by status")
    @PostMapping(path = "/get-by-status", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getByStatus(@Valid @RequestBody GetByStatusQuery query) {
        return handler.getByStatus(query).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }
    @Operation(summary = "Get Stock  expired by codes")
    @PostMapping(path = "/get-expred-by-codes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getExpiredByCodes(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getExpiredByCodes(query).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }


    @Operation(summary = "Get Stock  expired by codes")
    @PostMapping(path = "/get-no-expred-by-codes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getNoExpiredByCodes(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getNoExpiredByCodes(query).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }
    @Operation(summary = "Verify product existence")
    @PostMapping(path = "/verify-product-existance", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Boolean>> verifyProductExistance(@Valid @RequestBody GetByProCodeAndPharmaAndExpirationQuery query) {
        return handler.verifyProductExistance(query).map(ResponseEntity::ok);
    }


    @Operation(summary = "Get Stock by code")
    @PostMapping(path = "/check-stock", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupStockResponse>> checkStock(@Valid @RequestBody GetByCodeQuery query) {
        return handler.checkStock(query).map(e -> ResponseEntity.ok(new LookupStockResponse(true, e))).defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new LookupStockResponse(false, null)));
    }

    @Operation(summary = "Analyse stocks")
    @GetMapping(path = "/analyse", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<StockAnalyseResponse>> analyse(
            @RequestParam String status,
            @RequestParam String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return handler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }


//    @Operation(summary = "Check if stock is available for a pharmacy")
//    @PostMapping(path = "/check-stock", produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<?>> checkStock(@Valid @RequestBody GetByCodeQuery query) {
//        return handler.checkStock(query)
//                .map(available -> new LookupStockResponse(true, available))
//                .map(ResponseEntity::ok)
//                .defaultIfEmpty(new LookupStockResponse(false, null));
//
//    }
}
