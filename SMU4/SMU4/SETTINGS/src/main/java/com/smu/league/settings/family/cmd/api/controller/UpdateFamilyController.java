package com.smu.league.settings.family.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.family.cmd.api.command.FamilyUpdatedCommand;
import com.smu.league.settings.family.core.payload.FamilyPayload;
import com.smu.league.settings.family.query.api.handler.FamilyEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/family/update")
@Tag(name = "Family", description = "Data REST API for family resource")
public class UpdateFamilyController {
    private final FamilyEventHandler familyEventHandler;
    private final FamilyPayload familyPayload;

    @Operation(summary = "Update a family")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody FamilyUpdatedCommand command) {
        return familyPayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return familyEventHandler.update(command).flatMap(family -> {
                if (family != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
