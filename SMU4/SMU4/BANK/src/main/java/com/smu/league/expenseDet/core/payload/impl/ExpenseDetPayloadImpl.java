package com.smu.league.expenseDet.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.expenseDet.cmd.api.command.ExpenseDetUpdatedCommand;
import com.smu.league.expenseDet.core.payload.ExpenseDetPayload;
import com.smu.league.expenseDet.query.api.repository.ExpenseDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class ExpenseDetPayloadImpl implements ExpenseDetPayload {
    private final ExpenseDetRepository expenseDetRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }



    @Override
    public Mono<Boolean> updateException(ExpenseDetUpdatedCommand command) {
        return expenseDetRepository.findByExpenseDetCode(command.code()).flatMap(expenseDet -> {
            if (expenseDet != null) {
                return expenseDetRepository.existsByExpenseDetName(command.expenseDetName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return expenseDetRepository.findByExpenseDetName(command.expenseDetName()).flatMap(owner1 ->
                                Mono.just(!expenseDet.getExpenseDetCode().equals(owner1.getExpenseDetCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return expenseDetRepository.findByCodeDesc()
                .next()
                .map(last -> Code.generateExpenseDetCode(last.getExpenseDetCode()))
                .defaultIfEmpty("E1D1000000000");
    }
}
