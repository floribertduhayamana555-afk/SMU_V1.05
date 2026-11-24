package com.smu.league.user.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.UserChangeStatusCommand;
import com.smu.league.user.cmd.api.command.UserChangedRoleCommand;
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
@RequestMapping(path = "api/v1/smu/league/auth/user/change-role")
@Tag(name = "User", description = "Data REST API for user resource")
public class ChangeRoleUserController {
    private final UserEventHandler userEventHandler;

    @Operation(summary = "Change user role")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> changeRole (@Valid @RequestBody UserChangedRoleCommand command) {
        return userEventHandler.changeRole (command).flatMap(user -> {
            if (user != null)
                return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.ROLECHANGED)));
            else return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.FAILED)));
        });
    }
}
