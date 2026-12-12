package com.smu.league.bankAccount.query.api.controller;

import com.smu.league.bankAccount.query.api.dto.AllLookupBankAccountResponse;
import com.smu.league.bankAccount.query.api.dto.LookupBankAccountResponse;
import com.smu.league.bankAccount.query.api.handler.BankAccountQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/bank-account/lookup-bank-account/")
@Tag(name="BankAccount", description = "Data REST API for bankAccount resource")
@RequiredArgsConstructor
public class BankAccountLookupController {
    private final BankAccountQueryHandler bankAccountQueryHandler;

    @Operation(summary = "Get all bankAccounts")
    @GetMapping(path = "get-bank-accounts", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupBankAccountResponse>> getBankAccounts() {
        return bankAccountQueryHandler.findAll()
                .collectList()
                .map(bankAccountResponses -> new AllLookupBankAccountResponse(true, bankAccountResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get bankAccount by code")
    @PutMapping(path = "get-bank-account-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupBankAccountResponse>> getBankAccountById(@Valid@RequestBody GetByCodeQuery query) {
        return bankAccountQueryHandler.findByCode(query)
                .map(bankAccountResponse -> new LookupBankAccountResponse(true, bankAccountResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "BankAccount not found")))
                .map(ResponseEntity::ok);
    }

}
