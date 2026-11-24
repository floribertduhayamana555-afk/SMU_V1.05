package com.smu.league.operations.incident.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.operations.incident.cmd.api.command.UpdateIncidentCommand;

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
@RequestMapping(path = "api/v1/smu/league/operations/incident/update-incident")
@Tag(name = "Incidents", description = "Incident Endpoints")
public class UpdateIncidentController {

    private final IncidentEventHandler incidentEventHandler;



    @Operation(summary = "Update a incident")
    @PutMapping( produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> update(@Valid @RequestBody UpdateIncidentCommand command) {
        return incidentEventHandler.update(command)
                .map(t -> ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)))
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new MessageResponse(false, MSGRESP.FAILED))));
    }

}
