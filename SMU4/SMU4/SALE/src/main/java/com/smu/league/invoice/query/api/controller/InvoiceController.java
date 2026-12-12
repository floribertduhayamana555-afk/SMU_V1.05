package com.smu.league.invoice.query.api.controller;


import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.query.api.dto.AllLookupInvoiceResponse;
import com.smu.league.invoice.query.api.dto.LookupInvoiceResponse;
import com.smu.league.invoice.query.api.handler.InvoiceQueryHandler;
import com.smu.league.invoice.query.api.response.InvoiceAnalyseResponse;
import com.smu.league.invoice.query.api.response.InvoiceResponse;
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
@RequestMapping(path = "api/v1/smu/league/invoices/invoice/lookup")
@Tag(name = "Invoice", description = "Invoice Query Endpoints")
public class InvoiceController {

    private final InvoiceQueryHandler handler;

    @Operation(summary = "Get all Invoice")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupInvoiceResponse>> getAll() {
        return handler.getAll()
                .sort(Comparator.comparing(InvoiceResponse::logCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLookupInvoiceResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get Invoice by productCode")
    @PostMapping(path = "/get-by-productCode", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupInvoiceResponse>> getByCode(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getByCode(query)
                .map(e -> ResponseEntity.ok(new LookupInvoiceResponse(true, e)))
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new LookupInvoiceResponse(false, null)));
    }

    @Operation(summary = "Analyse sales")
    @GetMapping(path = "/analyse", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<InvoiceAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return handler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }

//    @Operation(summary = "Get Invoice by status")
//    @PostMapping(path = "/get-by-status", produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<AllLookupInvoiceResponse>> getByStatus(@Valid @RequestBody GetByStatusQuery query) {
//        return handler.getByStatus(query)
//                .collectList()
//                .map(list -> new AllLookupInvoiceResponse(true, list))
//                .map(ResponseEntity::ok);
//    }
}
