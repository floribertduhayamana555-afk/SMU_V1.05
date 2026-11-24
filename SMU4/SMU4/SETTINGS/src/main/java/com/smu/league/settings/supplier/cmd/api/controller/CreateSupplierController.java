package com.smu.league.settings.supplier.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.supplier.cmd.api.command.SupplierCreatedCommand;
import com.smu.league.settings.supplier.core.payload.SupplierPayload;
import com.smu.league.settings.supplier.query.api.handler.SupplierEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/settings/supplier/create")
@Tag(name = "Supplier", description = "Data REST API for supplier resource")
public class CreateSupplierController {
    private final SupplierPayload supplierPayload;
    private final SupplierEventHandler supplierEventHandler;

    @Operation(summary = "Create supplier")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody SupplierCreatedCommand command) {
        return supplierPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return supplierEventHandler.create(command).flatMap(supplier -> {
                if (supplier != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
