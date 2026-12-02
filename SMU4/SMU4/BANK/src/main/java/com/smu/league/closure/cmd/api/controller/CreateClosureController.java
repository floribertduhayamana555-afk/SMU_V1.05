package com.smu.league.closure.cmd.api.controller;

import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.closure.core.payload.ClosurePayload;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping(path = "api/v1/smu/league/banks/closure/create")
@Tag(name = "Closure", description = "Data REST API for closure resource")
public class CreateClosureController {
    private final ClosurePayload closurePayload;
    private final CrashEventHandler crashEventHandler;

    @Operation(summary = "Create closure")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> create(@Valid @RequestBody CrashClosedCommand command) {
        log.info("Processing closure request for date: {}, pharmacy: {}", command.dates(), command.pharmacyCode());
//        return closurePayload.createException(command).flatMap(exists -> {
//            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
//            else
            return crashEventHandler.close(command)
                    .flatMap(closure -> {
                        log.info("Closure result: {}", closure != null ? "SUCCESS" : "NULL");
                        if (closure != null)
                            return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                        else return Mono.just(ResponseEntity.badRequest()
                                .body(new MessageResponse(false, MSGRESP.FAILED)));
                    })
                    .onErrorResume(e -> {
                        log.error("Error during closure: {}", e.getMessage());
                        return Mono.just(ResponseEntity.badRequest()
                                .body(new MessageResponse(false, e.getMessage())));
                    })
                    .doOnSuccess(response -> log.info("Response sent: {}", response));
    }
}
