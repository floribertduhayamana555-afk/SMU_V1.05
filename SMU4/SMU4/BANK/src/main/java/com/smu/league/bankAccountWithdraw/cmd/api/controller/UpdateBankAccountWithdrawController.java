//package com.smu.league.bankAccountWithdraw.cmd.api.controller;
//
//import com.smu.league.bankAccountWithdraw.cmd.api.command.BankAccountWithdrawUpdatedCommand;
//import com.smu.league.bankAccountWithdraw.core.payload.BankAccountWithdrawPayload;
//import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawEventHandler;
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
//@RequestMapping(path = "api/v1/smu/league/banks/bank-account-withdraw/update")
//@Tag(name = "BankAccountWithdraw", description = "Data REST API for bankAccountWithdraw resource")
//public class UpdateBankAccountWithdrawController {
//    private final BankAccountWithdrawEventHandler bankAccountWithdrawEventHandler;
//    private final BankAccountWithdrawPayload bankAccountWithdrawPayload;
//
//    @Operation(summary = "Update a bankAccountWithdraw")
//    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<?>> update(@Valid @RequestBody BankAccountWithdrawUpdatedCommand command) {
//        return bankAccountWithdrawPayload.updateException(command).flatMap(exists -> {
//            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
//                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
//            else return bankAccountWithdrawEventHandler.update(command).flatMap(bankAccountWithdraw -> {
//                if (bankAccountWithdraw != null)
//                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
//                else return Mono.just(ResponseEntity.badRequest()
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//            });
//        });
//    }
//}
