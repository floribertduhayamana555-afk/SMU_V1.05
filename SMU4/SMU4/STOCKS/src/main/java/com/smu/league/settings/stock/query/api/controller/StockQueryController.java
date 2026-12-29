package com.smu.league.settings.stock.query.api.controller;
import com.smu.league.feign.query.query.*;
import com.smu.league.settings.stock.query.api.dto.AllLookupStockResponse;
import com.smu.league.settings.stock.query.api.dto.LookupStockResponse;
import com.smu.league.settings.stock.query.api.dto.ShelfLotsResponse;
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
import reactor.core.publisher.Flux;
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

    @Operation(summary = "Get Stock no expired by shelf")
    @PutMapping(path = "/get-no-expred-by-shelf", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupStockResponse>> getNoExpiredByShelf(@Valid @RequestBody GetByShelfAndPharmaQuery query) {
        return handler.getNoExpiredByShelf(query).map(list -> new LookupStockResponse(true, list)).map(ResponseEntity::ok);
    }


    @Operation(summary = "Get Stock  expired by shelf")
    @PutMapping(path = "/get-expred-by-shelf", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getExpiredByShelf(@Valid @RequestBody GetByShelfAndPharmaQuery query) {
        return handler.getExpiredByShelf(query).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }
    //GetByShelfAndPharmaAndLotQuery

    @Operation(summary = "Get Stock  expired by lot")
    @PutMapping(path = "/get-expred-by-lot", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getExpiredByLot(@Valid @RequestBody GetByShelfAndPharmaAndLotQuery query) {
        return handler.getExpiredByLot(query).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }


    @Operation(summary = "Get Stock no expired by lot")
    @PutMapping(path = "/get-no-expred-by-lot", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockResponse>> getNoExpiredByLot(@Valid @RequestBody GetByShelfAndPharmaAndLotQuery query) {
        return handler.getNoExpiredByLot(query).collectList().map(list -> new AllLookupStockResponse(true, list)).map(ResponseEntity::ok);
    }


    //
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




    @Operation(summary = "Analyse du stock")
    @PutMapping(path = "/analyse", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<StockAnalyseResponse>> analyse(@Valid @RequestBody GetByAnalysisQuery query) {
        return handler.analyse(query)
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get shelves with lots and quantities")
    @GetMapping(path = "/get-shelves-with-lots", produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<ShelfLotsResponse> getShelfsWithLots(
            @RequestParam(required = false) String pharmaCode,
            @RequestParam(required = false) String status) {
        return handler.getShelfsWithLots(pharmaCode, status);
    }


}
