package com.smu.league.closure.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.closure.query.api.dto.AllLookupClosureResponse;
import com.smu.league.closure.query.api.dto.LookupClosureResponse;
import com.smu.league.closure.query.api.handler.ClosureQueryHandler;
import com.smu.league.closure.query.api.response.ClosureAnalyseResponse;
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
@RequestMapping(path = "api/v1/smu/league/banks/closure/lookup-closure/")
@Tag(name="Closure", description = "Data REST API for closure resource")
@RequiredArgsConstructor
public class ClosureLookupController {
    private final ClosureQueryHandler closureQueryHandler;

    @Operation(summary = "Get all closures")
    @GetMapping(path = "get-closures", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupClosureResponse>> getClosures() {
        return closureQueryHandler.findAll()
                .collectList()
                .map(closureResponses -> new AllLookupClosureResponse(true, closureResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get closure by code")
    @PutMapping(path = "get-closure-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupClosureResponse>> getClosureById(@Valid@RequestBody GetByCodeQuery query) {
        return closureQueryHandler.findByCode(query)
                .map(closureResponse -> new LookupClosureResponse(true, closureResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Closure not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Analyse closures")
    @GetMapping(path = "analyse", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ClosureAnalyseResponse>> analyse(
            @RequestParam String status,
            @RequestParam String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return closureQueryHandler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }
}
