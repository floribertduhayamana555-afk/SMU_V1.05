package com.smu.league.settings.pharmacy.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyCreatedCommand;
import com.smu.league.settings.pharmacy.core.payload.PharmacyPayload;
import com.smu.league.settings.pharmacy.query.api.handler.PharmacyEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/settings/pharmacy/create")
@Tag(name = "Pharmacy", description = "Data REST API for pharmacy resource")
public class CreatePharmacyController {
    private final PharmacyPayload pharmacyPayload;
    private final PharmacyEventHandler pharmacyEventHandler;

    @Operation(summary = "Create pharmacy")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody PharmacyCreatedCommand command) {
        return pharmacyPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return pharmacyEventHandler.create(command).flatMap(pharmacy -> {
                if (pharmacy != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
