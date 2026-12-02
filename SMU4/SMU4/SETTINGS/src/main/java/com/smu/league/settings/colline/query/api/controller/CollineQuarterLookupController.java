package com.smu.league.settings.colline.query.api.controller;

import com.smu.league.settings.colline.query.api.dto.AllLookupCollineQuarterResponse;
import com.smu.league.settings.colline.query.api.dto.LookupCollineQuarterResponse;
import com.smu.league.settings.colline.query.api.handler.CollineQuarterQueryHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "api/v1/smu/league/settings/colline/lookup-colline-quarter/")
@Tag(name="Mapping", description = "Data REST API for colline quarter resource")
@RequiredArgsConstructor
public class CollineQuarterLookupController {
    private final CollineQuarterQueryHandler collineQuarterQueryHandler;

    @Operation(summary = "Get all collines quarters")
    @GetMapping(path = "get-collines-quarters", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupCollineQuarterResponse>> getCollinesQuarters() {
        return collineQuarterQueryHandler.findAll()
                .collectList()
                .map(collineQuarterResponses -> new AllLookupCollineQuarterResponse(true, collineQuarterResponses))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get colline quarter by id")
    @GetMapping(path = "get-colline-quarter-by-id/{collineQuarterId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupCollineQuarterResponse>> getCollineQuarterById(@PathVariable String collineQuarterId) {
        return collineQuarterQueryHandler.findById(collineQuarterId)
                .map(collineQuarterResponse -> new LookupCollineQuarterResponse(true, collineQuarterResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "CollineQuarter not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get collines quarters by zone id")
    @GetMapping(path = "get-collines-quarters-by-zone/{zoneId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupCollineQuarterResponse>> getCollinesQuartersByZoneId(@PathVariable String zoneId) {
        return collineQuarterQueryHandler.findByZoneId(zoneId)
                .collectList()
                .map(collineQuarterResponses -> new AllLookupCollineQuarterResponse(true, collineQuarterResponses))
                .map(ResponseEntity::ok);
    }
}
