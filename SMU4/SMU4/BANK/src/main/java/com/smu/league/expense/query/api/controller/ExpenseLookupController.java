package com.smu.league.expense.query.api.controller;

import com.smu.league.expense.query.api.response.ExpenseAnalyseResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expense.query.api.dto.AllLookupExpenseResponse;
import com.smu.league.expense.query.api.dto.LookupExpenseResponse;
import com.smu.league.expense.query.api.handler.ExpenseQueryHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/expense/lookup-expense/")
@Tag(name="Expense", description = "Data REST API for expense resource")
@RequiredArgsConstructor
public class ExpenseLookupController {
    private final ExpenseQueryHandler expenseQueryHandler;

    @Operation(summary = "Get all expenses")
    @GetMapping(path = "get-expenses", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupExpenseResponse>> getExpenses() {
        return expenseQueryHandler.findAll()
                .collectList()
                .map(expenseResponses -> new AllLookupExpenseResponse(true, expenseResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Get expense by code")
    @PutMapping(path = "get-expense-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupExpenseResponse>> getExpenseById(@Valid@RequestBody GetByCodeQuery query) {
        return expenseQueryHandler.findByCode(query)
                .map(expenseResponse -> new LookupExpenseResponse(true, expenseResponse))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found")))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Analyse des dépenses")
    @GetMapping(path = "/analyse")
    public Mono<ResponseEntity<ExpenseAnalyseResponse>> analyse(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String pharmacyCode,
            @RequestParam String start,
            @RequestParam String end) {
        return expenseQueryHandler.analyse(status, username, pharmacyCode, start, end)
                .map(ResponseEntity::ok);
    }


}
