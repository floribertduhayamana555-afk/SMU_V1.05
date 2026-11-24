package com.smu.league.bankAccount.cmd.api.controller;

import com.smu.league.bankAccount.cmd.api.command.BankAccountCreatedCommand;
import com.smu.league.bankAccount.core.payload.BankAccountPayload;
import com.smu.league.bankAccount.query.api.handler.BankAccountEventHandler;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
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
@RequestMapping(path = "api/v1/smu/league/banks/bank-account/create")
@Tag(name = "BankAccount", description = "Data REST API for bankAccount resource")
public class CreateBankAccountController {
    private final BankAccountPayload bankAccountPayload;
    private final BankAccountEventHandler bankAccountEventHandler;

    @Operation(summary = "Create bankAccount")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody BankAccountCreatedCommand command) {
        return bankAccountPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return bankAccountEventHandler.create(command).flatMap(bankAccount -> {
                if (bankAccount != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
