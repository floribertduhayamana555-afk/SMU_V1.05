package com.smu.league.settings.stockchechedbook.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookCreatedCommand;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookUpdatedCommand;
import com.smu.league.settings.stockchechedbook.core.payload.StockChechedBookPayload;
import com.smu.league.settings.stockchechedbook.query.api.repository.StockChechedBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class StockChechedBookPayloadImpl implements StockChechedBookPayload {
    private final StockChechedBookRepository stockChechedBookRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(StockChechedBookCreatedCommand command) {
        return stockChechedBookRepository.existsByShelfCodeAndPharmaCodeInCurrentWeek(command.shelfCode(), command.pharmaCode());
    }

    @Override
    public Mono<Boolean> updateException(StockChechedBookUpdatedCommand command) {
        return stockChechedBookRepository.findByStockChechedBookCode(command.code()).flatMap(stockChechedBook -> {
            if (stockChechedBook != null) {
                return stockChechedBookRepository.existsByShelfCodeAndPharmaCode(command.shelfCode(), command.pharmaCode()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return stockChechedBookRepository.findByShelfCodeAndPharmaCode(command.shelfCode(), command.pharmaCode()).flatMap(owner1 -> Mono.just(!stockChechedBook.getStockChechedBookCode().equals(owner1.getStockChechedBookCode())));
                    else return Mono.just(false);
                });
            }
            return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return stockChechedBookRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("SCB1000000000");
            }
            return stockChechedBookRepository.findByCodeDesc().next().map(last -> CODE.generateStockChechedBookCode(last.getStockChechedBookCode())).defaultIfEmpty("SCB1000000000");
        });
    }
}
