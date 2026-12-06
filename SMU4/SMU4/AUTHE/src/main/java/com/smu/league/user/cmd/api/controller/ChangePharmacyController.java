package com.smu.league.user.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.UserChangeStatusCommand;
import com.smu.league.user.cmd.api.command.UserUpdatedPharmaCommand;
import com.smu.league.user.query.api.handler.UserEventHandler;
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

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/user/change-user-pharmacy")
@Tag(name = "User", description = "Data REST API for user resource")
public class ChangePharmacyController {
    private final UserEventHandler userEventHandler;

    @Operation(summary = "Disable user")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> disable(@Valid @RequestBody UserUpdatedPharmaCommand command) {
        return userEventHandler.changePharma(command).flatMap(user -> {
            if (user != null)
                return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
            else return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.FAILED)));
        });
    }
}
