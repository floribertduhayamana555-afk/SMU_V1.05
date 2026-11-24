package com.smu.league.purchase.purchaseinvoicedet.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.purchase.purchaseinvoicedet.query.api.dto.AllLookupPurchaseDetResponse;
import com.smu.league.purchase.purchaseinvoicedet.query.api.dto.LookupPurchaseDetResponse;
import com.smu.league.purchase.purchaseinvoicedet.query.api.handler.PurchaseDetQueryHandler;
import com.smu.league.purchase.purchaseinvoicedet.query.api.response.PurchaseDetResponse;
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
@RequestMapping(path = "api/v1/smu/league/purchase/purchasedet/lookup")
@Tag(name = "PurchaseDet", description = "PurchaseDet Query Endpoints")
public class PurchaseDetQueryController {

    private final PurchaseDetQueryHandler handler;

    @Operation(summary = "Get all PurchaseDet")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupPurchaseDetResponse>> getAll() {
        return handler.getAll()
                .sort(Comparator.comparing(PurchaseDetResponse::logCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLookupPurchaseDetResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get PurchaseDet by productCode")
    @PostMapping(path = "/get-by-productCode", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupPurchaseDetResponse>> getByCode(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getByCode(query)
                .map(e -> ResponseEntity.ok(new LookupPurchaseDetResponse(true, e)))
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new LookupPurchaseDetResponse(false, null)));
    }

    @Operation(summary = "Get PurchaseDet by status")
    @PostMapping(path = "/get-by-status", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupPurchaseDetResponse>> getByStatus(@Valid @RequestBody GetByStatusQuery query) {
        return handler.getByStatus(query)
                .collectList()
                .map(list -> new AllLookupPurchaseDetResponse(true, list))
                .map(ResponseEntity::ok);
    }
}
