package com.smu.league.user.cmd.api.controller;

import com.smu.league.feign.core.dto.FieldsValidatorResponse;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.ResetPasswordCommand;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.handler.UserEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/user/reset-password")
@Tag(name = "User", description = "Data REST API for user resource")
public class ResetPasswordController {
    private final UserEventHandler userEventHandler;
    private final UserPayload userPayload;

    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Reset password")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> reset(@Valid @RequestBody ResetPasswordCommand command) {
        return userPayload.verifyPassword(command.password(), command.verifyPassword()).flatMap(passwordResponse -> {
            if (Boolean.FALSE.equals(passwordResponse.success())) {
                Map<String, String> errorValidator = new HashMap<>();
                errorValidator.put("verifyPassword", MSGRESP.VERIFY_PASSWORD);
                return Mono.just(new ResponseEntity<>(new FieldsValidatorResponse(false, errorValidator), HttpStatus.BAD_REQUEST));
            } else {
                return userEventHandler.resetPassword(command).map(user -> {
                    if (user != null) {
                        return ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED));
                    } else {
                        return new ResponseEntity<>(new MessageResponse(false, MSGRESP.ID_NOT_FOUND), HttpStatus.NOT_FOUND);
                    }
                });
            }
        });
    }
}
