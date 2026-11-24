package com.smu.league.closure.core.payload.impl;

import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.feign.common.Code;
import com.smu.league.closure.cmd.api.command.ClosureUpdatedCommand;
import com.smu.league.closure.core.payload.ClosurePayload;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class ClosurePayloadImpl implements ClosurePayload {
    private final ClosureRepository closureRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(CrashClosedCommand command) {
        return closureRepository.existsByUsername(command.username());
    }

    @Override
    public Mono<Boolean> updateException(ClosureUpdatedCommand command) {
        return closureRepository.findByClosureCode(command.code()).flatMap(closure -> {
            if (closure != null) {
                return closureRepository.existsByUsername(command.username()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return closureRepository.findByUsername(command.username()).flatMap(owner1 ->
                                Mono.just(!closure.getClosureCode().equals(owner1.getClosureCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return closureRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("C1E1000000000");}
            return closureRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateClosureCode(last.getClosureCode()))
                    .defaultIfEmpty("C1E1000000000");
        });
    }
}
