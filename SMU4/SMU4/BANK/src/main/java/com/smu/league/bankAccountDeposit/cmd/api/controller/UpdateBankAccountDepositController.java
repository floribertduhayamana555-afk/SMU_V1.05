//package com.smu.league.bankAccountDeposit.cmd.api.controller;
//
//import com.smu.league.bankAccountDeposit.cmd.api.command.BankAccountDepositUpdatedCommand;
//import com.smu.league.bankAccountDeposit.core.payload.BankAccountDepositPayload;
//import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositEventHandler;
//import com.smu.league.feign.core.dto.MessageResponse;
//import com.smu.league.feign.core.utils.MSGRESP;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Mono;
//
//@RequiredArgsConstructor
//@RestController
//@RequestMapping(path = "api/v1/smu/league/banks/bank-account-deposit/update")
//@Tag(name = "BankAccountDeposit", description = "Data REST API for bankAccountDeposit resource")
//public class UpdateBankAccountDepositController {
//    private final BankAccountDepositEventHandler bankAccountDepositEventHandler;
//    private final BankAccountDepositPayload bankAccountDepositPayload;
//
//    @Operation(summary = "Update a bankAccountDeposit")
//    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<?>> update(@Valid @RequestBody BankAccountDepositUpdatedCommand command) {
//        return bankAccountDepositPayload.updateException(command).flatMap(exists -> {
//            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
//                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
//            else return bankAccountDepositEventHandler.update(command).flatMap(bankAccountDeposit -> {
//                if (bankAccountDeposit != null)
//                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
//                else return Mono.just(ResponseEntity.badRequest()
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//            });
//        });
//    }
//}
