package com.smu.league.user.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.exception.response.UsernameException;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.user.cmd.api.command.UserUpdatedCommand;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.handler.UserEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/user/update-user")
@Tag(name = "User", description = "Data REST API for user resource")
public class UpdateUserController {
    private final UserPayload userPayload;
    private final UserEventHandler userEventHandler;

    @Operation(summary = "Update user")
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> update(@Valid @ModelAttribute UserUpdatedCommand command) {
        log.info("Update user request received for userCode: {}", command.userCode());
        try {
            return userPayload.updateException(command)
                    .flatMap(validationResponse -> {
                        log.info("Validation passed, proceeding to update user");
                        return userEventHandler.update(command);
                    })
                    .flatMap(user -> {
                        if (user != null) {
                            log.info("User updated successfully: {}", user.getUserCode());
                            return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                        } else {
                            log.error("User update returned null");
                            return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.FAILED)));
                        }
                    })
                    .onErrorResume(e -> {
                        log.error("Error updating user: {}", e.getMessage(), e);
                        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new MessageResponse(false, "Error: " + e.getMessage())));
                    });
        } catch (UsernameException e) {
            log.error("UsernameException: {}", e.getMessage());
            return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, e.getMessage())));
        } catch (Exception e) {
            log.error("Unexpected exception in update controller: {}", e.getMessage(), e);
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse(false, "An unexpected error occurred: " + e.getMessage())));
        }
    }
}
