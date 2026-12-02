package com.smu.league.settings.commune.query.api.controller;

import com.smu.league.settings.commune.query.api.dto.AllLookupCommuneResponse;
import com.smu.league.settings.commune.query.api.dto.LookupCommuneResponse;
import com.smu.league.settings.commune.query.api.handler.CommuneQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/commune/lookup-commune/")
@Tag(name="Mapping", description = "Data REST API for commune resource")
@RequiredArgsConstructor
public class CommuneLookupController {
    private final CommuneQueryHandler communeQueryHandler;

    @Operation(summary = "Get all communes")
    @GetMapping(path = "get-communes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupCommuneResponse>> getCommunes() {
        return communeQueryHandler.findAll()
                .collectList()
                .map(communeResponses -> new AllLookupCommuneResponse(true, communeResponses))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get commune by id")
    @GetMapping(path = "get-commune-by-id/{communeId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupCommuneResponse>> getCommuneById(@PathVariable String communeId) {
        return communeQueryHandler.findById(communeId)
                .map(communeResponse -> new LookupCommuneResponse(true, communeResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Commune not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get communes by province id")
    @GetMapping(path = "get-communes-by-province/{provinceId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupCommuneResponse>> getCommunesByProvinceId(@PathVariable String provinceId) {
        return communeQueryHandler.findByProvinceId(provinceId)
                .collectList()
                .map(communeResponses -> new AllLookupCommuneResponse(true, communeResponses))
                .map(ResponseEntity::ok);
    }
}
