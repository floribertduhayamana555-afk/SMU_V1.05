package com.smu.league.settings.pharmacy.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedAddressCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedCommand;
import com.smu.league.settings.pharmacy.core.payload.PharmacyPayload;
import com.smu.league.settings.pharmacy.query.api.handler.PharmacyEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/pharmacy/update-address")
@Tag(name = "Pharmacy", description = "Data REST API for pharmacy resource")
public class UpdateAddressPharmacyController {
    private final PharmacyEventHandler pharmacyEventHandler;
    private final PharmacyPayload pharmacyPayload;

    @Operation(summary = "Update a pharmacy")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody PharmacyUpdatedAddressCommand command) {
        return pharmacyPayload.updateAddressException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NOT_FOUND)));
            else return pharmacyEventHandler.updateAddres(command).flatMap(pharmacy -> {
                if (pharmacy != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
