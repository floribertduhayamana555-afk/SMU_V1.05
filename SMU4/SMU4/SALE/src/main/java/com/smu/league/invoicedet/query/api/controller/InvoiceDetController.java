package com.smu.league.invoicedet.query.api.controller;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoicedet.query.api.dto.AllLookupInvoiceDetResponse;
import com.smu.league.invoicedet.query.api.dto.LookupInvoiceDetResponse;
import com.smu.league.invoicedet.query.api.handler.InvoiceDetQueryHandler;
import com.smu.league.invoicedet.query.api.response.InvoiceDetResponse;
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
@RequestMapping(path = "api/v1/smu/league/invoices/invoice-det/lookup")
@Tag(name = "InvoiceDet", description = "InvoiceDet Query Endpoints")
public class InvoiceDetController {

    private final InvoiceDetQueryHandler handler;

    @Operation(summary = "Get all InvoiceDet")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupInvoiceDetResponse>> getAll() {
        return handler.getAll()
                .sort(Comparator.comparing(InvoiceDetResponse::logCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLookupInvoiceDetResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get InvoiceDet by productCode")
    @PostMapping(path = "/get-by-productCode", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupInvoiceDetResponse>> getByCode(@Valid @RequestBody GetByCodeQuery query) {
        return handler.getByCode(query)
                .map(e -> ResponseEntity.ok(new LookupInvoiceDetResponse(true, e)))
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new LookupInvoiceDetResponse(false, null)));
    }

 
}
