package com.smu.league.settings.type.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.type.cmd.api.command.TypeUpdatedCommand;
import com.smu.league.settings.type.core.payload.TypePayload;
import com.smu.league.settings.type.query.api.handler.TypeEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/type/update")
@Tag(name = "Type", description = "Data REST API for type resource")
public class UpdateTypeController {
    private final TypeEventHandler typeEventHandler;
    private final TypePayload typePayload;

    @Operation(summary = "Update a type")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody TypeUpdatedCommand command) {
        return typePayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return typeEventHandler.update(command).flatMap(type -> {
                if (type != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
