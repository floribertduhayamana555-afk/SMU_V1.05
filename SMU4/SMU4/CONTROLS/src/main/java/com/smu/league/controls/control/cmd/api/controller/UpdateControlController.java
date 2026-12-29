//package com.smu.league.controls.control.cmd.api.controller;
//
////import com.smu.league.feign.core.dto.MessageResponse;
////import com.smu.league.feign.core.utils.MSGRESP;
//import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
//import com.smu.league.controls.control.core.payload.ControlPayload;
//import com.smu.league.controls.control.query.api.handler.ControlEventHandler;
//import com.smu.league.feign.core.dto.MessageResponse;
//import com.smu.league.feign.core.utils.MSGRESP;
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
//@RequestMapping(path = "api/v1/smu/league/controls/control/update")
//@Tag(name = "Control", description = "Data REST API for control resource")
//public class UpdateControlController {
//    private final ControlEventHandler controlEventHandler;
//    private final ControlPayload controlPayload;
//
//    @Operation(summary = "Update a control")
//    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<?>> update(@Valid @RequestBody ControlUpdatedCommand command) {
//        return controlPayload.updateException(command).flatMap(exists -> {
//            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
//                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
//            else return controlEventHandler.update(command).flatMap(control -> {
//                if (control != null)
//                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
//                else return Mono.just(ResponseEntity.badRequest()
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//            });
//        });
//    }
//}
