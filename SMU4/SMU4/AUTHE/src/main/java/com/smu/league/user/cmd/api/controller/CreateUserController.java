package com.smu.league.user.cmd.api.controller;

import com.smu.league.feign.core.dto.FieldsValidatorResponse;
import com.smu.league.feign.core.dto.MessageResponse;
//MessageResponse
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.UserCreatedSecondCommand;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.handler.UserEventHandler;
import com.smu.league.user.cmd.api.command.UserCreatedCommand;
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
@RequestMapping(path = "api/v1/smu/league/auth/user/create-user")
@Tag(name = "User", description = "Data REST API for user resource")
public class CreateUserController {
    private final UserPayload userPayload;
    private final UserEventHandler userEventHandler;

    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Create User")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<? extends Record>> create(@Valid @ModelAttribute UserCreatedSecondCommand command) {
        return userPayload.createException(command.username()).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) {
                Map<String, String> errorValidator = new HashMap<>();
                errorValidator.put("username", MSGRESP.NAME_EXIST);
                return Mono.just(new ResponseEntity<>(new FieldsValidatorResponse(false, errorValidator), HttpStatus.BAD_REQUEST));
            }
            else {
                return userPayload.verifyPassword(command.password(), command.password1()).flatMap(passwordResponse -> {
                    if (Boolean.FALSE.equals(passwordResponse.success())) {
                        Map<String, String> errorValidator = new HashMap<>();
                        errorValidator.put("verifyPassword", MSGRESP.VERIFY_PASSWORD);
                        return Mono.just(new ResponseEntity<>(new FieldsValidatorResponse(false, errorValidator), HttpStatus.BAD_REQUEST));
                    } else {
                        return userEventHandler.create(command).flatMap(user -> {
                            if (user != null)
                                return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                            else return Mono.just(ResponseEntity.badRequest()
                                    .body(new MessageResponse(false, MSGRESP.FAILED)));
                        });
                    }
                });
            }
        });
    }
}
