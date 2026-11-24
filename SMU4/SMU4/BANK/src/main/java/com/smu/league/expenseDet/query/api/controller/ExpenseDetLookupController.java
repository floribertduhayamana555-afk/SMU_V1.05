package com.smu.league.expenseDet.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expenseDet.query.api.dto.AllLookupExpenseDetResponse;
import com.smu.league.expenseDet.query.api.dto.LookupExpenseDetResponse;
import com.smu.league.expenseDet.query.api.handler.ExpenseDetQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/expenseDet/lookup-expenseDet/")
@Tag(name="Expense", description = "Data REST API for expenseDet resource")
@RequiredArgsConstructor
public class ExpenseDetLookupController {
    private final ExpenseDetQueryHandler expenseDetQueryHandler;

    @Operation(summary = "Get all expenseDets")
    @GetMapping(path = "get-expenseDets", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupExpenseDetResponse>> getExpenseDets() {
        return expenseDetQueryHandler.findAll()
                .collectList()
                .map(expenseDetResponses -> new AllLookupExpenseDetResponse(true, expenseDetResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get expenseDet by code")
    @PutMapping(path = "get-expenseDet-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupExpenseDetResponse>> getExpenseDetById(@Valid@RequestBody GetByCodeQuery query) {
        return expenseDetQueryHandler.findByCode(query)
                .map(expenseDetResponse -> new LookupExpenseDetResponse(true, expenseDetResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "ExpenseDet not found")))
                .map(ResponseEntity::ok);
    }
}
