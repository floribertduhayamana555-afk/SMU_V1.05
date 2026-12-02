package com.smu.league.bankAccountWithdraw.cmd.api.controller;

import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawCreatedCommand;
import com.smu.league.bankAccountWithdraw.core.payload.BankAccountWithdrawPayload;
import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawEventHandler;
import com.smu.league.crash.query.api.handler.CrashEventHandler;
import com.smu.league.crash.query.api.handler.impl.CrashEventHandlerImpl;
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
@RequestMapping(path = "api/v1/smu/league/banks/bank-account-withdraw/create")
@Tag(name = "BankAccountWithdraw", description = "Data REST API for bankAccountWithdraw resource")
public class CreateBankAccountWithdrawController {
    private final BankAccountWithdrawPayload bankAccountWithdrawPayload;
    private final CrashEventHandler crashEventHandler;

    @Operation(summary = "Create bankAccountWithdraw")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody BankAccountWithdrawCreatedCommand command) {
        return bankAccountWithdrawPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return crashEventHandler.withdraw(command).flatMap(bankAccountWithdraw -> {
                if (bankAccountWithdraw != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
