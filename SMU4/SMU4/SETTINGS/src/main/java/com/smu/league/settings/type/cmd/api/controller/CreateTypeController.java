package com.smu.league.settings.type.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.type.cmd.api.command.TypeCreatedCommand;
import com.smu.league.settings.type.core.payload.TypePayload;
import com.smu.league.settings.type.query.api.handler.TypeEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/settings/type/create")
@Tag(name = "Type", description = "Data REST API for type resource")
public class CreateTypeController {
    private final TypePayload typePayload;
    private final TypeEventHandler typeEventHandler;

    @Operation(summary = "Create type")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody TypeCreatedCommand command) {
        return typePayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return typeEventHandler.create(command).flatMap(type -> {
                if (type != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
