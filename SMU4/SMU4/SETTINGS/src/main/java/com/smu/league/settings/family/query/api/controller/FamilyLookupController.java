package com.smu.league.settings.family.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.family.query.api.dto.AllLookupFamilyResponse;
import com.smu.league.settings.family.query.api.dto.LookupFamilyResponse;
import com.smu.league.settings.family.query.api.handler.FamilyQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/family/lookup-family/")
@Tag(name="Family", description = "Data REST API for family resource")
@RequiredArgsConstructor
public class FamilyLookupController {
    private final FamilyQueryHandler familyQueryHandler;

    @Operation(summary = "Get all families")
    @GetMapping(path = "get-families", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupFamilyResponse>> getFamilies() {
        return familyQueryHandler.findAll()
                .collectList()
                .map(familyResponses -> new AllLookupFamilyResponse(true, familyResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get family by code")
    @PutMapping(path = "get-family-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupFamilyResponse>> getFamilyById(@Valid@RequestBody GetByCodeQuery query) {
        return familyQueryHandler.findByCode(query)
                .map(familyResponse -> new LookupFamilyResponse(true, familyResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Family not found")))
                .map(ResponseEntity::ok);
    }
}
