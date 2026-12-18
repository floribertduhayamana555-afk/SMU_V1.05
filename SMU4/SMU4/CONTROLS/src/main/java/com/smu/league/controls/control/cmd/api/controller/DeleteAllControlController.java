package com.smu.league.controls.control.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.controls.control.query.api.handler.ControlEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/controls/control/delete-all")
@Tag(name = "Control", description = "Data REST API for control resource")
public class DeleteAllControlController {
    private final ControlEventHandler controlEventHandler;

    @Operation(summary = "Delete all controls")
    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> deleteAll() {
        return controlEventHandler.deleteAll()
                .then(Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.DELETED))))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED))));
    }
}
