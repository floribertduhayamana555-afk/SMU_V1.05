package com.smu.league.settings.stockchechedbook.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
import com.smu.league.settings.stockchechedbook.query.api.dto.AllLookupStockChechedBookResponse;
import com.smu.league.settings.stockchechedbook.query.api.dto.LookupStockChechedBookResponse;
import com.smu.league.settings.stockchechedbook.query.api.handler.StockChechedBookQueryHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "api/v1/smu/league/stocks/stockchechedbook/lookup-stockchechedbook/")
@Tag(name="StockChechedBook", description = "Data REST API for stockchechedbook resource")
@RequiredArgsConstructor
public class StockChechedBookLookupController {
    private final StockChechedBookQueryHandler stockChechedBookQueryHandler;

    @Operation(summary = "Get all stockchechedbooks")
    @GetMapping(path = "get-stockchechedbooks", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockChechedBookResponse>> getStockChechedBooks() {
        return stockChechedBookQueryHandler.findAll()
                .collectList()
                .map(stockChechedBookResponses -> new AllLookupStockChechedBookResponse(true, stockChechedBookResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get stockchechedbook by code")
    @PutMapping(path = "get-stockchechedbook-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupStockChechedBookResponse>> getStockChechedBookById(@Valid@RequestBody GetByCodeQuery query) {
        return stockChechedBookQueryHandler.findByCode(query)
                .map(stockChechedBookResponse -> new LookupStockChechedBookResponse(true, stockChechedBookResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "StockChechedBook not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get stockchechedbooks by filters (day, pharmacy, user, qtyStatus)")
    @PutMapping(path = "get-stock-cheched-books-by-filters", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupStockChechedBookResponse>> getStockChechedBooksByFilters(@Valid @RequestBody GetByDateAndUserAndPharmacyAndStatusQuery query) {
        return stockChechedBookQueryHandler.findByFilters(query)
                .collectList()
                .map(stockChechedBookResponses -> new AllLookupStockChechedBookResponse(true, stockChechedBookResponses))
                .map(ResponseEntity::ok);
    }
}
