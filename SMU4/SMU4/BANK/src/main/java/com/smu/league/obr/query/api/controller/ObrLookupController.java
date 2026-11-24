package com.smu.league.obr.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.obr.query.api.dto.AllLookupObrResponse;
import com.smu.league.obr.query.api.dto.LookupObrResponse;
import com.smu.league.obr.query.api.handler.ObrQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/obr/lookup-obr/")
@Tag(name="Obr", description = "Data REST API for obr resource")
@RequiredArgsConstructor
public class ObrLookupController {
    private final ObrQueryHandler obrQueryHandler;

    @Operation(summary = "Get all obrs")
    @GetMapping(path = "get-obrs", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupObrResponse>> getObrs() {
        return obrQueryHandler.findAll()
                .collectList()
                .map(obrResponses -> new AllLookupObrResponse(true, obrResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get obr by code")
    @PutMapping(path = "get-obr-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupObrResponse>> getObrById(@Valid@RequestBody GetByCodeQuery query) {
        return obrQueryHandler.findByCode(query)
                .map(obrResponse -> new LookupObrResponse(true, obrResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Obr not found")))
                .map(ResponseEntity::ok);
    }
}
