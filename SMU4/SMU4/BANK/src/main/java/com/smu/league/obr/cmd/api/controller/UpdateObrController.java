package com.smu.league.obr.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.obr.cmd.api.command.ObrUpdatedCommand;
import com.smu.league.obr.core.payload.ObrPayload;
import com.smu.league.obr.query.api.handler.ObrEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/obr/update")
@Tag(name = "Obr", description = "Data REST API for obr resource")
public class UpdateObrController {
    private final ObrEventHandler obrEventHandler;
    private final ObrPayload obrPayload;

    @Operation(summary = "Update an obr")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody ObrUpdatedCommand command) {
        return obrPayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return obrEventHandler.update(command).flatMap(obr -> {
                if (obr != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
