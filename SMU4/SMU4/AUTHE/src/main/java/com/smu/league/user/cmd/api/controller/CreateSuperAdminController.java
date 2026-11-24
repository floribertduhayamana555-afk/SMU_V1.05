package com.smu.league.user.cmd.api.controller;

import com.smu.league.feign.core.dto.FieldsValidatorResponse;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.SuperUserItCreatedCommand;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.handler.UserEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/user")
@Tag(name = "User", description = "Data REST API for user resource")
public class CreateSuperAdminController {
    private final UserPayload userPayload;
    private final UserEventHandler userEventHandler;

    @Operation(summary = "Create super admin")
    @PostMapping(value = "/create-super-admin", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody SuperUserItCreatedCommand command) {
        // Vérifier si un super admin existe déjà
//        return userPayload.verifyExistenceOfUserAtLeastOne()
//                .flatMap(noSuperAdminExists -> {
//                    if (Boolean.FALSE.equals(noSuperAdminExists)) {
//                        Map<String, String> errorValidator = new HashMap<>();
//                        errorValidator.put("error", MSGRESP.CREATED_EXCE_SUPER);
//                        return Mono.just(new ResponseEntity<>(
//                                new FieldsValidatorResponse(false, errorValidator),
//                                HttpStatus.BAD_REQUEST
//                        ));
//                    }
                    return userPayload.verifyPassword(command.password(), command.verifyPassword())
                            .flatMap(passwordResponse -> {
                                if (Boolean.FALSE.equals(passwordResponse.success())) {
                                    Map<String, String> errorValidator = new HashMap<>();
                                    errorValidator.put("verifyPassword", MSGRESP.VERIFY_PASSWORD);
                                    return Mono.just(new ResponseEntity<>(
                                            new FieldsValidatorResponse(false, errorValidator),
                                            HttpStatus.BAD_REQUEST
                                    ));
                                } else {
                                    return userEventHandler.createSuperAdmin(command)
                                            .flatMap(user -> {
                                                if (user != null) {
                                                    return Mono.just(ResponseEntity.ok(
                                                            new MessageResponse(true, MSGRESP.CREATED)
                                                    ));
                                                } else {
                                                    return Mono.just(ResponseEntity.badRequest().body(
                                                            new MessageResponse(false, MSGRESP.FAILED)
                                                    ));
                                                }
                                            });
                                }
                            });
//                });
    }
}
