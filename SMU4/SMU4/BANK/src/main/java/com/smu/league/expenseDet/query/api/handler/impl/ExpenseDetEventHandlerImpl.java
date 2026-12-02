package com.smu.league.expenseDet.query.api.handler.impl;

import com.smu.league.bankAccount.cmd.api.command.BankAccountUpdatedCommand;
import com.smu.league.bankAccount.core.model.BankAccount;
import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expense.cmd.api.command.ExpenseUpdatedCommand;
import com.smu.league.expense.core.model.Expense;
import com.smu.league.expense.core.payload.ExpensePayload;
import com.smu.league.expense.query.api.repository.ExpenseRepository;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetUpdatedCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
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
                                                            .status(STATUS.ENABLE.getCode())
                                                            .username(command.username())
                                                            .logCreatedAt(LOGCREATED.AT())
                                                            .logCreatedDate(LOGCREATED.DATE())
                                                            .logCreatedMonth(LOGCREATED.MONTH())
                                                            .logCreatedYear(LOGCREATED.YEAR())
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
                                            .username(command.username())
                                            .pharmaName(command.pharmaName())
                                            .pharmaCode(command.pharmaCode())
                                            .expenseDate(LOGCREATED.DATE())
                                            .status(STATUS.ENABLE.getCode())
                                            .logCreatedAt(LOGCREATED.AT())
                                            .logCreatedDate(LOGCREATED.DATE())
                                            .logCreatedMonth(LOGCREATED.MONTH())
                                            .logCreatedYear(LOGCREATED.YEAR())
                                            .build();

                                    return template.insert(expense)
                                            .doOnNext(saved -> log.info(
                                                    "[CREATE] Expense sauvegardé = {}", saved.getExpenseCode()));
                                })
                )
                .thenReturn(ResponseEntity.ok().build());
    }


    @Override
    public Mono<ExpenseDet> update(ExpenseDetUpdatedCommand command) {
        return expenseDetRepository.findByExpenseDetCode(command.code()).flatMap(expenseDet -> {
            double oldAmount = expenseDet.getAmount();
            double newAmount = command.amount();
            String expenseCode = expenseDet.getExpenseCode();

            expenseDet.setExpenseDetName(command.expenseDetName());
            expenseDet.setAmount(newAmount);
            expenseDet.setQuantity(command.quantity());
            expenseDet.setExpenseTypeCode(command.expenseTypeCode());
            expenseDet.setExpenseTypeName(command.expenseTypeName());
            expenseDet.setExpenseDate(command.expenseDate());

            return expenseDetRepository.save(expenseDet)
                    .flatMap(savedDet -> expenseRepository.findByExpenseCode(expenseCode)
                            .flatMap(expense -> {
                                double currentExpenseAmount = Double.parseDouble(expense.getAmount());
                                double updatedExpenseAmount = currentExpenseAmount - oldAmount + newAmount;
                                expense.setAmount(String.valueOf(updatedExpenseAmount));
                                return expenseRepository.save(expense).thenReturn(savedDet);
                            }));
        });
    }
}
