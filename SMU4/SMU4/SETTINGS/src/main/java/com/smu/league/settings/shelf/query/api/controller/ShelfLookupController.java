package com.smu.league.settings.shelf.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.shelf.query.api.dto.AllLookupShelfResponse;
import com.smu.league.settings.shelf.query.api.dto.LookupShelfResponse;
import com.smu.league.settings.shelf.query.api.handler.ShelfQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/shelf/lookup-shelf/")
@Tag(name="Shelf", description = "Data REST API for shelf resource")
@RequiredArgsConstructor
public class ShelfLookupController {
    private final ShelfQueryHandler shelfQueryHandler;

    @Operation(summary = "Get all shelves")
    @GetMapping(path = "get-shelves", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupShelfResponse>> getShelves() {
        return shelfQueryHandler.findAll()
                .collectList()
                .map(shelfResponses -> new AllLookupShelfResponse(true, shelfResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get shelf by code")
    @PutMapping(path = "get-shelf-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupShelfResponse>> getShelfById(@Valid@RequestBody GetByCodeQuery query) {
        return shelfQueryHandler.findByCode(query)
                .map(shelfResponse -> new LookupShelfResponse(true, shelfResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Shelf not found")))
                .map(ResponseEntity::ok);
    }
}
