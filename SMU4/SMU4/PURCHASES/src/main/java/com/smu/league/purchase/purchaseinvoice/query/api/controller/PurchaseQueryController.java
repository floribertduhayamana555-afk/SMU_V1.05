package com.smu.league.purchase.purchaseinvoice.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.purchase.purchaseinvoice.query.api.dto.AllLookupPurchaseResponse;
import com.smu.league.purchase.purchaseinvoice.query.api.dto.LookupPurchaseResponse;
import com.smu.league.purchase.purchaseinvoice.query.api.handler.PurchaseQueryHandler;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseAnalyseResponse;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;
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
@RequestMapping(path = "api/v1/smu/league/purchase/purchase/lookup")
@Tag(name = "Purchase", description = "Purchase Query Endpoints")
public class PurchaseQueryController {

    private final PurchaseQueryHandler handler;

    @Operation(summary = "Get all Purchase")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupPurchaseResponse>> getAll() {
        return handler.getAll()
                .sort(Comparator.comparing(PurchaseResponse::logCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLookupPurchaseResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get Purchase by productCode")
    @PostMapping(path = "/get-by-productCode", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupPurchaseResponse>> getByCode(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getByCode(query)
                .map(e -> ResponseEntity.ok(new LookupPurchaseResponse(true, e)))
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new LookupPurchaseResponse(false, null)));
    }

    @Operation(summary = "Get Purchase by status")
    @PostMapping(path = "/get-by-status", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupPurchaseResponse>> getByStatus(@Valid @RequestBody GetByStatusQuery query) {
        return handler.getByStatus(query)
                .collectList()
                .map(list -> new AllLookupPurchaseResponse(true, list))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Analyse des achats (factures et détails)")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<PurchaseAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String pharmaCode,
            @RequestParam(required = false) String supplierCode,
            @RequestParam String start,
            @RequestParam String end) {
        return handler.analyse(status, pharmaCode, supplierCode, start, end)
                .map(ResponseEntity::ok);
    }


}
