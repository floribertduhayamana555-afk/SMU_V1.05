package com.smu.league.crash.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.crash.query.api.dto.AllLookupCrashResponse;
import com.smu.league.crash.query.api.response.CrashAnalyseResponse;
import com.smu.league.crash.query.api.response.CrashSumByStatusResponse;
import com.smu.league.feign.query.query.CrashSumQuery;
import com.smu.league.crash.query.api.dto.LookupCrashResponse;
import com.smu.league.crash.query.api.handler.CrashQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/crash/lookup-crash/")
@Tag(name="Crash", description = "Data REST API for crash resource")
@RequiredArgsConstructor
public class CrashLookupController {
    private final CrashQueryHandler crashQueryHandler;

    @Operation(summary = "Get all crashes")
    @GetMapping(path = "get-crashes", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupCrashResponse>> getCrashes() {
        return crashQueryHandler.findAll()
                .collectList()
                .map(crashResponses -> new AllLookupCrashResponse(true, crashResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get crash by code")
    @PutMapping(path = "get-crash-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupCrashResponse>> getCrashById(@Valid@RequestBody GetByCodeQuery query) {
        return crashQueryHandler.findByCode(query)
                .map(crashResponse -> new LookupCrashResponse(true, crashResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Crash not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get sum of amounts by status (04 and 05) with optional filters")
    @PutMapping(path = "get-sum-by-status-in-crash", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<CrashSumByStatusResponse>> getSumByStatus(@Valid @RequestBody CrashSumQuery query) {
        return crashQueryHandler.getSumByStatus(query)
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Analyse crashes")
    @GetMapping(path = "analyse", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<CrashAnalyseResponse>> analyse(
            @RequestParam String status,
            @RequestParam String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return crashQueryHandler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }
}
