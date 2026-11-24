package com.smu.league.expenseDet.query.api.handler.impl;

import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expense.core.model.Expense;
import com.smu.league.expense.core.payload.ExpensePayload;
import com.smu.league.expense.query.api.repository.ExpenseRepository;
import com.smu.league.feign.common.Code;
import com.smu.league.feign.common.LogCreated;
import com.smu.league.feign.common.Status;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetCreatedCommand;
import com.smu.league.expenseDet.core.model.ExpenseDet;
import com.smu.league.expenseDet.core.payload.ExpenseDetPayload;
import com.smu.league.expenseDet.query.api.handler.ExpenseDetEventHandler;
import com.smu.league.expenseDet.query.api.repository.ExpenseDetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpenseDetEventHandlerImpl implements ExpenseDetEventHandler {
    private final ExpenseDetRepository expenseDetRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseDetPayload expenseDetPayload;
    private final ExpensePayload expensePayload;
    private final R2dbcEntityTemplate template;

    @Override
    public Mono<ResponseEntity<Void>> create(ExpenseCreatedCommand command) {
        double totalAmount = command.expenseDetCreatedCommandList().stream().mapToDouble(ExpenseDetCreatedCommand::amout).sum();
        return expensePayload.getCode()
                .doOnNext(expenseCode -> log.info("[CREATE] expenseCode généré = {}", expenseCode))
                .flatMap(expenseCode ->
                        Flux.fromIterable(command.expenseDetCreatedCommandList())
                                .concatMap(detCommand ->
                                        expenseDetPayload.getCode()
                                                .doOnNext(detCode -> log.info(
                                                        "[CREATE] detCode généré = {} pour {}",
                                                        detCode, detCommand.expenseDetName()))
                                                .flatMap(detCode -> {
                                                    ExpenseDet expenseDet = ExpenseDet.builder()
                                                            .expenseDetId(UUID.randomUUID().toString())
                                                            .expenseDetCode(detCode)
                                                            .expenseCode(expenseCode)
                                                            .expenseDetName(detCommand.expenseDetName())
                                                            .price(detCommand.price())
                                                            .amount(detCommand.amout())
                                                            .pharmaCode(command.pharmaCode())
                                                            .pharmaName(command.pharmaName())
                                                            .quantity(detCommand.quantity())
                                                            .expenseTypeCode(detCommand.expenseTypeCode())
                                                            .expenseTypeName(detCommand.expenseTypeName())
                                                            .expenseDate(detCommand.expenseDetDate())
                                                            .status(Status.ENABLE.getCode())
                                                            .userFullname(command.user())
                                                            .logCreatedAt(LogCreated.AT())
                                                            .logCreatedDate(LogCreated.DATE())
                                                            .logCreatedMonth(LogCreated.MONTH())
                                                            .logCreatedYear(LogCreated.YEAR())
                                                            .build();
                                                    return template.insert(expenseDet)
                                                            .doOnNext(savedDet -> log.info(
                                                                    "[CREATE] ExpenseDet sauvegardé = {}",
                                                                    savedDet.getExpenseDetCode()));
                                                })
                                )
                                .collectList()
                                .flatMap(savedExpenseDets -> {
                                    Expense expense = Expense.builder()
                                            .expenseId(UUID.randomUUID().toString())
                                            .expenseCode(expenseCode)
                                            .amount(String.valueOf(totalAmount))
                                            .userFullname(command.user())
                                            .pharmaName(command.pharmaName())
                                            .pharmaCode(command.pharmaCode())
                                            .expenseDate(LogCreated.DATE())
                                            .status(Status.ENABLE.getCode())
                                            .logCreatedAt(LogCreated.AT())
                                            .logCreatedDate(LogCreated.DATE())
                                            .logCreatedMonth(LogCreated.MONTH())
                                            .logCreatedYear(LogCreated.YEAR())
                                            .build();

                                    return template.insert(expense)
                                            .doOnNext(saved -> log.info(
                                                    "[CREATE] Expense sauvegardé = {}", saved.getExpenseCode()));
                                })
                )
                .thenReturn(ResponseEntity.ok().build());
    }


}
