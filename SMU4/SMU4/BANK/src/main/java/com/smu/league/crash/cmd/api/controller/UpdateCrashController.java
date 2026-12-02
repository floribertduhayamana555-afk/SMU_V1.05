//package com.smu.league.crash.cmd.api.controller;
//
//import com.smu.league.feign.core.dto.MessageResponse;
//import com.smu.league.feign.core.utils.MSGRESP;
//import com.smu.league.crash.cmd.api.command.CrashUpdatedCommand;
//import com.smu.league.crash.core.payload.CrashPayload;
//import com.smu.league.crash.query.api.handler.CrashEventHandler;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Mono;
//
//@RequiredArgsConstructor
//@RestController
//@RequestMapping(path = "api/v1/smu/league/banks/crash/update")
//@Tag(name = "Crash", description = "Data REST API for crash resource")
//public class UpdateCrashController {
//    private final CrashEventHandler crashEventHandler;
//    private final CrashPayload crashPayload;
//
//    @Operation(summary = "Update a crash")
//    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<?>> update(@Valid @RequestBody CrashUpdatedCommand command) {
//        return crashPayload.updateException(command).flatMap(exists -> {
//            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
//                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
//            else return crashEventHandler.update(command).flatMap(crash -> {
//                if (crash != null)
//                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
//                else return Mono.just(ResponseEntity.badRequest()
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//            });
//        });
//    }
//}
