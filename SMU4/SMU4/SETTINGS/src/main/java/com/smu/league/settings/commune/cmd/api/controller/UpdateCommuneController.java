package com.smu.league.settings.commune.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.commune.cmd.api.command.CommuneUpdatedCommand;
import com.smu.league.settings.commune.core.model.Commune;
import com.smu.league.settings.commune.core.payload.CommunePayload;
import com.smu.league.settings.commune.query.api.handler.CommuneEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "api/v1/smu/league/settings/commune/update")
@Tag(name = "Mapping", description = "Data REST API for commune resource")
public class UpdateCommuneController {
    private final CommuneEventHandler communeEventHandler;
    private final CommunePayload communePayload;

    @Operation(summary = "Update a commune")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody CommuneUpdatedCommand command) {
        return communePayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return communeEventHandler.update(command).flatMap(commune -> {
                if (commune != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
