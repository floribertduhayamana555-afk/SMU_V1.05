package com.smu.league.expense.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.expense.cmd.api.command.ExpenseCreatedCommand;
import com.smu.league.expense.cmd.api.command.ExpenseUpdatedCommand;
import com.smu.league.expense.core.payload.ExpensePayload;
import com.smu.league.expense.query.api.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class ExpensePayloadImpl implements ExpensePayload {
    private final ExpenseRepository expenseRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(ExpenseCreatedCommand command) {
        return Mono.just(false);
    }

    @Override
    public Mono<Boolean> updateException(ExpenseUpdatedCommand command) {
        return expenseRepository.findByExpenseCode(command.code()).flatMap(expense -> {
            if (expense != null) {
                return Mono.just(false);
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return expenseRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("E1E1000000000");}
            return expenseRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateExpenseCode(last.getExpenseCode()))
                    .defaultIfEmpty("E1E1000000000");
        });
    }
}
