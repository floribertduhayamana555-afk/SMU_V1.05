package com.smu.league.operations.incident.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.incident.query.api.dto.AllLookupIncidentResponse;
import com.smu.league.operations.incident.query.api.dto.LookupIncidentResponse;
import com.smu.league.operations.incident.query.api.handler.IncidentQueryHandler;
import com.smu.league.operations.incident.query.api.response.IncidentResponse;
import com.smu.league.operations.query.api.response.IncidentAnalyseResponse;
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
@RequestMapping(path = "api/v1/smu/league/operations/incident/lookup")
@Tag(name = "Incidents", description = "Incident Endpoints")
public class IncidentQueryController {

    private final IncidentQueryHandler incidentQueryHandler;

    @Operation(summary = "Display all incidents")
    @GetMapping(path = "/get-all", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupIncidentResponse>> getAllIncidents() {
        return incidentQueryHandler.getAllIncidents()
                .sort(Comparator.comparing(IncidentResponse::incidentCode,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collectList()
                .map(list -> new AllLookupIncidentResponse(true, list))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Get incident by incidentCode")
    @PostMapping(path = "/get-by-incident-incidentCode", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupIncidentResponse>> getByIncidentCode(@Valid @RequestBody GetByCodeQuery query) {
        return incidentQueryHandler.getIncidentByCode(query)
                .map(t -> new LookupIncidentResponse(true, t))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Search incidents by name")
    @GetMapping(path = "/search-by-name", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupIncidentResponse>> searchByName(@RequestParam String name) {
        return incidentQueryHandler.searchByName(name)
                .collectList()
                .map(list -> new AllLookupIncidentResponse(true, list))
                .map(ResponseEntity::ok);
    }



    @Operation(summary = "Analyse des incidents")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<IncidentAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String pharmaCode,
            @RequestParam String start,
            @RequestParam String end) {
        return incidentQueryHandler.analyse(status, username, pharmaCode, start, end)
                .map(ResponseEntity::ok);
    }


}
