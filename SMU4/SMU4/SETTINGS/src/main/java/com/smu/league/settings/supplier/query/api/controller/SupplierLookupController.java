package com.smu.league.settings.supplier.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.supplier.query.api.dto.AllLookupSupplierResponse;
import com.smu.league.settings.supplier.query.api.dto.LookupSupplierResponse;
import com.smu.league.settings.supplier.query.api.handler.SupplierQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/supplier/lookup-supplier/")
@Tag(name="Supplier", description = "Data REST API for supplier resource")
@RequiredArgsConstructor
public class SupplierLookupController {
    private final SupplierQueryHandler supplierQueryHandler;

    @Operation(summary = "Get all suppliers")
    @GetMapping(path = "get-suppliers", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupSupplierResponse>> getSuppliers() {
        return supplierQueryHandler.findAll()
                .collectList()
                .map(supplierResponses -> new AllLookupSupplierResponse(true, supplierResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get supplier by code")
    @PutMapping(path = "get-supplier-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupSupplierResponse>> getSupplierById(@Valid@RequestBody GetByCodeQuery query) {
        return supplierQueryHandler.findByCode(query)
                .map(supplierResponse -> new LookupSupplierResponse(true, supplierResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Supplier not found")))
                .map(ResponseEntity::ok);
    }
}
