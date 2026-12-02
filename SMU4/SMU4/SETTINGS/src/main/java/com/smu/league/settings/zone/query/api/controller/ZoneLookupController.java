package com.smu.league.settings.zone.query.api.controller;

import com.smu.league.settings.zone.query.api.dto.AllLookupZoneResponse;
import com.smu.league.settings.zone.query.api.dto.LookupZoneResponse;
import com.smu.league.settings.zone.query.api.handler.ZoneQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/zone/lookup-zone/")
@Tag(name="Mapping", description = "Data REST API for zone resource")
@RequiredArgsConstructor
public class ZoneLookupController {
    private final ZoneQueryHandler zoneQueryHandler;

    @Operation(summary = "Get all zones")
    @GetMapping(path = "get-zones", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupZoneResponse>> getZones() {
        return zoneQueryHandler.findAll()
                .collectList()
                .map(zoneResponses -> new AllLookupZoneResponse(true, zoneResponses))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get zone by id")
    @GetMapping(path = "get-zone-by-id/{zoneId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupZoneResponse>> getZoneById(@PathVariable String zoneId) {
        return zoneQueryHandler.findById(zoneId)
                .map(zoneResponse -> new LookupZoneResponse(true, zoneResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Zone not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get zones by commune id")
    @GetMapping(path = "get-zones-by-commune/{communeId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupZoneResponse>> getZonesByCommuneId(@PathVariable String communeId) {
        return zoneQueryHandler.findByCommuneId(communeId)
                .collectList()
                .map(zoneResponses -> new AllLookupZoneResponse(true, zoneResponses))
                .map(ResponseEntity::ok);
    }
}
