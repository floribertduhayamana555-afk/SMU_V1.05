package com.smu.league.role.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.role.cmd.api.command.RoleCreatedCommand;
import com.smu.league.role.core.payload.RolePayload;
//import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.role.query.api.handler.RoleEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/auth/role/create-role")
@Tag(name = "Role", description = "Data REST API for role resource")
public class CreateRoleController {
    private final RoleEventHandler roleEventHandler;
    private final RolePayload rolePayload;

    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Create role")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody RoleCreatedCommand command) {
        return rolePayload.createException(command).flatMap(messageResponse -> {
            if (!messageResponse.success()) {
                return Mono.just(new ResponseEntity<>(new MessageResponse(false,
                        messageResponse.message()), HttpStatus.BAD_REQUEST));
            }
            return roleEventHandler.create(command).flatMap(role -> {
                if (role != null) {
                    return Mono.just(new ResponseEntity<>(new MessageResponse(true,
                            MSGRESP.CREATED), HttpStatus.CREATED));
                } else {
                    return Mono.just(new ResponseEntity<>(new MessageResponse(false,
                            "Échec de la création du rôle"), HttpStatus.INTERNAL_SERVER_ERROR));
                }
            });
        });
    }
}
