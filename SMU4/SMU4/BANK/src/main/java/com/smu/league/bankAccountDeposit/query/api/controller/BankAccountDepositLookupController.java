package com.smu.league.bankAccountDeposit.query.api.controller;

import com.smu.league.bankAccountDeposit.query.api.dto.AllLookupBankAccountDepositResponse;
import com.smu.league.bankAccountDeposit.query.api.dto.LookupBankAccountDepositResponse;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositQueryHandler;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositAnalyseResponse;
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
@RequestMapping(path = "api/v1/smu/league/banks/bank-account-deposit/lookup-bank-account/")
@Tag(name="BankAccountDeposit", description = "Data REST API for bankAccountDeposit resource")
@RequiredArgsConstructor
public class BankAccountDepositLookupController {
    private final BankAccountDepositQueryHandler bankAccountDepositQueryHandler;

    @Operation(summary = "Get all bankAccountDeposits")
    @GetMapping(path = "get-bank-account-deposits", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupBankAccountDepositResponse>> getBankAccountDeposits() {
        return bankAccountDepositQueryHandler.findAll()
                .collectList()
                .map(bankAccountDepositResponses -> new AllLookupBankAccountDepositResponse(true, bankAccountDepositResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get bankAccountDeposit by code")
    @PutMapping(path = "get-bank-account-deposit-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupBankAccountDepositResponse>> getBankAccountDepositById(@Valid@RequestBody GetByCodeQuery query) {
        return bankAccountDepositQueryHandler.findByCode(query)
                .map(bankAccountDepositResponse -> new LookupBankAccountDepositResponse(true, bankAccountDepositResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "BankAccountDeposit not found")))
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Analyse des dépôts bancaires")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<BankAccountDepositAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return bankAccountDepositQueryHandler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }



}
