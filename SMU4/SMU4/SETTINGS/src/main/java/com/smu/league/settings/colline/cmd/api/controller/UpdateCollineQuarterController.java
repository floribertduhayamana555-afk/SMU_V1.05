package com.smu.league.settings.colline.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import com.smu.league.settings.colline.core.model.CollineQuarter;
import com.smu.league.settings.colline.core.payload.CollineQuarterPayload;
import com.smu.league.settings.colline.query.api.handler.CollineQuarterEventHandler;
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

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "api/v1/smu/league/settings/colline/update")
@Tag(name = "Mapping", description = "Data REST API for colline quarter resource")
public class UpdateCollineQuarterController {
    private final CollineQuarterEventHandler collineQuarterEventHandler;
    private final CollineQuarterPayload collineQuarterPayload;

    @Operation(summary = "Update a colline quarter")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody CollineQuarterUpdatedCommand command) {
        return collineQuarterPayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return collineQuarterEventHandler.update(command).flatMap(collineQuarter -> {
                if (collineQuarter != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
