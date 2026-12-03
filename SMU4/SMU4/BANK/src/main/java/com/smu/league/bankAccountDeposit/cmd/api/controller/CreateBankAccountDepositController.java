package com.smu.league.bankAccountDeposit.cmd.api.controller;

import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositCreatedCommand;
import com.smu.league.bankAccountDeposit.core.payload.BankAccountDepositPayload;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositEventHandler;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/bank-account-deposit/create")
@Tag(name = "BankAccountDeposit", description = "Data REST API for bankAccountDeposit resource")
public class CreateBankAccountDepositController {
    private final BankAccountDepositPayload bankAccountDepositPayload;
    private final CrashEventHandler crashEventHandler;

    @Operation(summary = "Create bankAccountDeposit")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody BankAccountDepositCreatedCommand command) {
        return bankAccountDepositPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.TRANSACTION_EXIST)));
            else return crashEventHandler.deposit(command).flatMap(bankAccountDeposit -> {
                if (bankAccountDeposit != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
