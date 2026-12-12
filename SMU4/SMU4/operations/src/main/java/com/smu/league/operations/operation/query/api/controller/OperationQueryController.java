package com.smu.league.operations.operation.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.operation.query.api.dto.AllLookupOperationResponse;
import com.smu.league.operations.operation.query.api.dto.LookupOperationResponse;
import com.smu.league.operations.operation.query.api.handler.OperationQueryHandler;
import com.smu.league.operations.operation.query.api.response.OperationResponse;
import com.smu.league.operations.query.api.response.OperationAnalyseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Comparator;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/operations/operation/lookup")
@Tag(name = "Operations", description = "Operation Endpoints")
public class OperationQueryController {

    private final OperationQueryHandler operationQueryHandler;

    @Operation(summary = "Display all operations")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupOperationResponse>> getAllOperations() {
        return operationQueryHandler.getAllOperations()
                .sort(Comparator.comparing(OperationResponse::operationCode,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLookupOperationResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get operation by operationCode")
    @PostMapping(path = "/get-by-operation-operationCode", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupOperationResponse>> getByOperationCode(@Valid @RequestBody GetByCodeQuery query) {
        return operationQueryHandler.getOperationByCode(query)
                .map(t -> new LookupOperationResponse(true, t))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Search operations by name")
    @GetMapping(path = "/search-by-name", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupOperationResponse>> searchByName(@RequestParam String name) {
        return operationQueryHandler.searchByName(name)
                .collectList()
                .map(list -> new AllLookupOperationResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Analyse du journal des modifications système")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<OperationAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String pharmaCode,
            @RequestParam String start,
            @RequestParam String end) {
        return operationQueryHandler.analyse(status, username, pharmaCode, start, end)
                .map(ResponseEntity::ok);
    }
}
