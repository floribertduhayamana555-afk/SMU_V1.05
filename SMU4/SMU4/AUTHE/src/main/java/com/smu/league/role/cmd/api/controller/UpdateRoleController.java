package com.smu.league.role.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.role.cmd.api.command.RoleUpdatedCommand;
import com.smu.league.role.core.payload.RolePayload;
import com.smu.league.feign.core.utils.MSGRESP;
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
@RequestMapping(path = "api/v1/smu/league/auth/role/update-role")
@Tag(name = "Role", description = "Data REST API for role resource")
public class UpdateRoleController {
    private final RoleEventHandler roleEventHandler;
    private final RolePayload rolePayload;

    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update role")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update (@Valid @RequestBody RoleUpdatedCommand command) {
        return rolePayload.regexpRoleId(command.roleId()).flatMap(messageResponse -> {
            if (!messageResponse.success()) {
                return Mono.just(new ResponseEntity<>(new MessageResponse(false,
                        messageResponse.message()), HttpStatus.BAD_REQUEST));
            }
//            return rolePayload.verifyingRoleId(command.roleId()).flatMap(verifyingResponse -> {
//                if (!verifyingResponse.success()) {
//                    return Mono.just(new ResponseEntity<>(new MessageResponse(false,
//                            verifyingResponse.message()), HttpStatus.BAD_REQUEST));
//                }
//                return rolePayload.updateException(command).flatMap(regexpResponse -> {
//                    if (!regexpResponse.success()) {
//                        return Mono.just(new ResponseEntity<>(new MessageResponse(false,
//                                regexpResponse.message()), HttpStatus.BAD_REQUEST));
////                    }
                    return roleEventHandler.update(command)
                            .flatMap(role -> {
                                if (role != null) {
                                    return Mono.just(new ResponseEntity<>(new MessageResponse(true,
                                            MSGRESP.UPDATED), HttpStatus.OK));
                                } else {
                                    return Mono.just(new ResponseEntity<>(new MessageResponse(false,
                                            MSGRESP.UPDATED), HttpStatus.INTERNAL_SERVER_ERROR));
                                }
                            });
                });
//            });
//        });
    }
}
