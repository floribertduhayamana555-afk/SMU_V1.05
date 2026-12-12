package com.smu.league.bankAccountWithdraw.query.api.controller;

import com.smu.league.bankAccountWithdraw.query.api.dto.AllLookupBankAccountWithdrawResponse;
import com.smu.league.bankAccountWithdraw.query.api.dto.LookupBankAccountWithdrawResponse;
import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawQueryHandler;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawAnalyseResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "api/v1/smu/league/banks/bank-account-withdraw/lookup-bank-account/")
@Tag(name="BankAccountWithdraw", description = "Data REST API for bankAccountWithdraw resource")
@RequiredArgsConstructor
public class BankAccountWithdrawLookupController {
    private final BankAccountWithdrawQueryHandler bankAccountWithdrawQueryHandler;

    @Operation(summary = "Get all bankAccountWithdraws")
    @GetMapping(path = "get-bank-account-withdraws", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupBankAccountWithdrawResponse>> getBankAccountWithdraws() {
        return bankAccountWithdrawQueryHandler.findAll()
                .collectList()
                .map(bankAccountWithdrawResponses -> new AllLookupBankAccountWithdrawResponse(true, bankAccountWithdrawResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get bankAccountWithdraw by code")
    @PutMapping(path = "get-bank-account-withdraw-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupBankAccountWithdrawResponse>> getBankAccountWithdrawById(@Valid@RequestBody GetByCodeQuery query) {
        return bankAccountWithdrawQueryHandler.findByCode(query)
                .map(bankAccountWithdrawResponse -> new LookupBankAccountWithdrawResponse(true, bankAccountWithdrawResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "BankAccountWithdraw not found")))
                .map(ResponseEntity::ok);
    }





    @Operation(summary = "Analyse des retraits bancaires")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<BankAccountWithdrawAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return bankAccountWithdrawQueryHandler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }


}
