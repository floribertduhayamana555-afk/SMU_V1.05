package com.smu.league.controls.control.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.core.payload.ControlPayload;
import com.smu.league.controls.control.query.api.handler.ControlEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/controls/control/create")
@Tag(name = "Control", description = "Data REST API for control resource")
public class CreateControlController {
    private final ControlPayload controlPayload;
    private final ControlEventHandler controlEventHandler;

    @Operation(summary = "Create control")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody ControlCreatedCommand command) {
        return controlPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return controlEventHandler.create(command).flatMap(control -> {
                if (control != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
