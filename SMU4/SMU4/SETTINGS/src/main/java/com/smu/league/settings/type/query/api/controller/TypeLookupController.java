package com.smu.league.settings.type.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.type.query.api.dto.AllLookupTypeResponse;
import com.smu.league.settings.type.query.api.dto.LookupTypeResponse;
import com.smu.league.settings.type.query.api.handler.TypeQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/type/lookup-type/")
@Tag(name="Type", description = "Data REST API for type resource")
@RequiredArgsConstructor
public class TypeLookupController {
    private final TypeQueryHandler typeQueryHandler;

    @Operation(summary = "Get all types")
    @GetMapping(path = "get-types", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupTypeResponse>> getTypes() {
        return typeQueryHandler.findAll()
                .collectList()
                .map(typeResponses -> new AllLookupTypeResponse(true, typeResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get type by code")
    @PutMapping(path = "get-type-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupTypeResponse>> getTypeById(@Valid@RequestBody GetByCodeQuery query) {
        return typeQueryHandler.findByCode(query)
                .map(typeResponse -> new LookupTypeResponse(true, typeResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Type not found")))
                .map(ResponseEntity::ok);
    }
}
