package com.smu.league.controls.control.query.api.controller;

import com.smu.league.controls.control.query.api.response.ControlAnalyseResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.controls.control.query.api.dto.AllLookupControlResponse;
import com.smu.league.controls.control.query.api.dto.LookupControlResponse;
import com.smu.league.controls.control.query.api.handler.ControlQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/controls/control/lookup-control/")
@Tag(name="Control", description = "Data REST API for control resource")
@RequiredArgsConstructor
public class ControlLookupController {
    private final ControlQueryHandler controlQueryHandler;

    @Operation(summary = "Get all controls")
    @GetMapping(path = "get-controls", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupControlResponse>> getControls() {
        return controlQueryHandler.findAll()
                .collectList()
                .map(controlResponses -> new AllLookupControlResponse(true, controlResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get control by code")
    @PutMapping(path = "get-control-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupControlResponse>> getControlById(@Valid@RequestBody GetByCodeQuery query) {
        return controlQueryHandler.findByCode(query)
                .map(controlResponse -> new LookupControlResponse(true, controlResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Control not found")))
                .map(ResponseEntity::ok);
    }



    @Operation(summary = "Analyse des contrôles en pharmacie")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<ControlAnalyseResponse>> analyse(
            @RequestParam(required = false) String controlStatus,
            @RequestParam(required = false) String controlType,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return controlQueryHandler.analyse(controlStatus, controlType, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }
}
