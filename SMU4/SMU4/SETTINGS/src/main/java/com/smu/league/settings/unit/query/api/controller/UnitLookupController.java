package com.smu.league.settings.unit.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.unit.query.api.dto.AllLookupUnitResponse;
import com.smu.league.settings.unit.query.api.dto.LookupUnitResponse;
import com.smu.league.settings.unit.query.api.handler.UnitQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/unit/lookup-unit/")
@Tag(name="Unit", description = "Data REST API for unit resource")
@RequiredArgsConstructor
public class UnitLookupController {
    private final UnitQueryHandler unitQueryHandler;

    @Operation(summary = "Get all units")
    @GetMapping(path = "get-units", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupUnitResponse>> getUnits() {
        return unitQueryHandler.findAll()
                .collectList()
                .map(unitResponses -> new AllLookupUnitResponse(true, unitResponses))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get unit by id")
    @GetMapping(path = "get-unit-by-id/{unitId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupUnitResponse>> getUnitById(@PathVariable String unitId) {
        return unitQueryHandler.findById(unitId)
                .map(unitResponse -> new LookupUnitResponse(true, unitResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Unit not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get unit by code")
    @PutMapping(path = "get-unit-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupUnitResponse>> getUnitByCode(@Valid@RequestBody GetByCodeQuery query) {
        return unitQueryHandler.findByCode(query)
                .map(unitResponse -> new LookupUnitResponse(true, unitResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Unit not found")))
                .map(ResponseEntity::ok);
    }
}
