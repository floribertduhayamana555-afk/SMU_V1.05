package com.smu.league.expenseDet.cmd.api.controller;

import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetCreatedCommand;
import com.smu.league.expenseDet.core.payload.ExpenseDetPayload;
import com.smu.league.expenseDet.query.api.handler.ExpenseDetEventHandler;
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
@RequestMapping(path = "api/v1/smu/league/banks/expense/create")
@Tag(name = "Expense", description = "Data REST API for expenseDet resource")
public class CreateExpenseDetController {
    private final ExpenseDetPayload expenseDetPayload;
    private final ExpenseDetEventHandler expenseDetEventHandler;

    @Operation(summary = "Create expenseDet")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody ExpenseCreatedCommand command) {
         return expenseDetEventHandler.create(command).flatMap(expenseDet -> {
                if (expenseDet != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
    }
}
