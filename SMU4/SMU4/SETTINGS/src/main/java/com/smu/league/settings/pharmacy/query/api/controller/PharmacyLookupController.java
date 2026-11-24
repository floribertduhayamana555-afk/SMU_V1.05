package com.smu.league.settings.pharmacy.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.pharmacy.query.api.dto.AllLookupPharmacyResponse;
import com.smu.league.feign.query.dto.LookupPharmacyResponse;
import com.smu.league.settings.pharmacy.query.api.handler.PharmacyQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/pharmacy/lookup-pharmacy/")
@Tag(name="Pharmacy", description = "Data REST API for pharmacy resource")
@RequiredArgsConstructor
public class PharmacyLookupController {
    private final PharmacyQueryHandler pharmacyQueryHandler;

    @Operation(summary = "Get all pharmacies")
    @GetMapping(path = "get-pharmacies", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupPharmacyResponse>> getPharmacies() {
        return pharmacyQueryHandler.findAll()
                .collectList()
                .map(pharmacyResponses -> new AllLookupPharmacyResponse(true, pharmacyResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get pharmacy by code")
    @PutMapping(path = "get-pharmacy-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupPharmacyResponse>> getPharmacyById(@Valid@RequestBody GetByCodeQuery query) {
        return pharmacyQueryHandler.findByCode(query)
                .map(pharmacyResponse -> new LookupPharmacyResponse(true, pharmacyResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Pharmacy not found")))
                .map(ResponseEntity::ok);
    }
}
