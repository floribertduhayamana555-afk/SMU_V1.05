package com.smu.league.settings.shelf.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.settings.shelf.cmd.api.command.ShelfCreatedCommand;
import com.smu.league.settings.shelf.cmd.api.command.ShelfUpdatedCommand;
import com.smu.league.settings.shelf.core.payload.ShelfPayload;
import com.smu.league.settings.shelf.query.api.repository.ShelfRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class ShelfPayloadImpl implements ShelfPayload {
    private final ShelfRepository shelfRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(ShelfCreatedCommand command) {
        return shelfRepository.existsByShelfName(command.shelfName());
    }

    @Override
    public Mono<Boolean> updateException(ShelfUpdatedCommand command) {
        return shelfRepository.findByShelfCode(command.code()).flatMap(shelf -> {
            if (shelf != null) {
                return shelfRepository.existsByShelfName(command.shelfName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return shelfRepository.findByShelfName(command.shelfName()).flatMap(owner1 ->
                                Mono.just(!shelf.getShelfCode().equals(owner1.getShelfCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return shelfRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("S1F1000000000");
            }
            return shelfRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateShelfCode(last.getShelfCode()))
                    .defaultIfEmpty("S1F1000000000");
        });
    }
}
