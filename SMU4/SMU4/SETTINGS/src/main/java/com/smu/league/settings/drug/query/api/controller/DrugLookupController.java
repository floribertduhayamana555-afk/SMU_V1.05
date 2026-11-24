package com.smu.league.settings.drug.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.drug.query.api.dto.AllLookupDrugResponse;
import com.smu.league.settings.drug.query.api.dto.LookupDrugResponse;
import com.smu.league.settings.drug.query.api.handler.DrugQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/drug/lookup-drug/")
@Tag(name="Drug", description = "Data REST API for drug resource")
@RequiredArgsConstructor
public class DrugLookupController {
    private final DrugQueryHandler drugQueryHandler;

    @Operation(summary = "Get all drugs")
    @GetMapping(path = "get-drugs", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupDrugResponse>> getDrugs() {
        return drugQueryHandler.findAll()
                .collectList()
                .map(drugResponses -> new AllLookupDrugResponse(true, drugResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get drug by code")
    @PutMapping(path = "get-drug-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupDrugResponse>> getDrugById(@Valid@RequestBody GetByCodeQuery query) {
        return drugQueryHandler.findByCode(query)
                .map(drugResponse -> new LookupDrugResponse(true, drugResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Drug not found")))
                .map(ResponseEntity::ok);
    }
}
