package com.smu.league.operations.incident.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.operations.incident.cmd.api.command.UpdateStatusCommand;
import com.smu.league.operations.incident.query.api.handler.IncidentEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/operations/incident/disable-incident")
@Tag(name = "Incidents", description = "Incident Endpoints")
public class DisableIncidentController {

    private final IncidentEventHandler incidentEventHandler;



    @Operation(summary = "Update a incident")
    @PutMapping( produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> disable(@Valid @RequestBody UpdateStatusCommand command) {
        return incidentEventHandler.disable(command)
                .map(t -> ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)))
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new MessageResponse(false, MSGRESP.FAILED))));
    }

}
