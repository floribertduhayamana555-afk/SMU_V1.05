package com.smu.league.settings.packge.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.packge.query.api.dto.AllLookupPackgeResponse;
import com.smu.league.settings.packge.query.api.dto.LookupPackgeResponse;
import com.smu.league.settings.packge.query.api.handler.PackgeQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/package/lookup-package/")
@Tag(name="Packge", description = "Data REST API for package resource")
@RequiredArgsConstructor
public class PackgeLookupController {
    private final PackgeQueryHandler packageQueryHandler;

    @Operation(summary = "Get all packages")
    @GetMapping(path = "get-packages", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupPackgeResponse>> getPackges() {
        return packageQueryHandler.findAll()
                .collectList()
                .map(packageResponses -> new AllLookupPackgeResponse(true, packageResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get package by code")
    @PutMapping(path = "get-package-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupPackgeResponse>> getPackgeById(@Valid@RequestBody GetByCodeQuery query) {
        return packageQueryHandler.findByCode(query)
                .map(packageResponse -> new LookupPackgeResponse(true, packageResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Packge not found")))
                .map(ResponseEntity::ok);
    }
}
