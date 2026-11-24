package com.smu.league.operations.operation.cmd.api.controller;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;import com.smu.league.operations.operation.cmd.api.command.UpdateStatusCommand;
import com.smu.league.operations.operation.query.api.handler.OperationEventHandler;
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

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/operations/operation/enable-operation")
@Tag(name = "Operations", description = "Operation Endpoints")
public class EnableOperationController {

    private final OperationEventHandler operationEventHandler;

    @Operation(summary = "Create a operation")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> enable(@Valid @RequestBody UpdateStatusCommand command) {
        return operationEventHandler.enable(command)
                .map(t -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(new MessageResponse(true, MSGRESP.CREATED)))
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new MessageResponse(false, MSGRESP.FAILED))));
    }

}
