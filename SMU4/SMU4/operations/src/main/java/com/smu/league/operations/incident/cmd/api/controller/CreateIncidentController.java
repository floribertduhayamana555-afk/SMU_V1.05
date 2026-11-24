package com.smu.league.operations.incident.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.operations.incident.cmd.api.command.CreateIncidentCommand;
import com.smu.league.operations.incident.query.api.handler.IncidentEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/operations/incident/create-incident")
@Tag(name = "Incidents", description = "Incident Endpoints")
public class CreateIncidentController {

    private final IncidentEventHandler incidentEventHandler;

    @Operation(summary = "Create a incident")
    @PostMapping( produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> create(@Valid @RequestBody CreateIncidentCommand command) {
        return incidentEventHandler.create(command)
                .map(t -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new MessageResponse(true, MSGRESP.CREATED)))
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new MessageResponse(false, MSGRESP.FAILED))));
    }



}
