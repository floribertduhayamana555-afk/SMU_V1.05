package com.smu.league.settings.packge.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;

import com.smu.league.settings.packge.cmd.api.command.PackgeUpdatedCommand;
import com.smu.league.settings.packge.core.payload.PackgePayload;
import com.smu.league.settings.packge.query.api.handler.PackgeEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/package/update")
@Tag(name = "Packge", description = "Data REST API for package resource")
public class UpdatePackgeController {
    private final PackgeEventHandler packageEventHandler;
    private final PackgePayload packagePayload;

    @Operation(summary = "Update a package")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody PackgeUpdatedCommand command) {
        return packagePayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return packageEventHandler.update(command).flatMap(pkg -> {
                if (pkg != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
