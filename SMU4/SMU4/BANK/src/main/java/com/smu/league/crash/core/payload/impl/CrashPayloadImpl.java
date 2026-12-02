package com.smu.league.crash.core.payload.impl;

import com.smu.league.feign.cmd.CrashCreatedCommand;
import com.smu.league.feign.common.CODE;
import com.smu.league.crash.cmd.api.command.CloseUpdatedCommand;
import com.smu.league.crash.core.payload.CrashPayload;
import com.smu.league.crash.query.api.repository.CrashRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class CrashPayloadImpl implements CrashPayload {
    private final CrashRepository crashRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(CrashCreatedCommand command) {
        return crashRepository.existsByMotif(command.motif());
    }

//    @Override
//    public Mono<Boolean> updateException(CloseUpdatedCommand command) {
//        return crashRepository.findByCrashCode(command.code()).flatMap(crash -> {
//            if (crash != null) {
//                return crashRepository.existsByMotif(command.motif()).flatMap(exists -> {
//                    if (Boolean.TRUE.equals(exists))
//                        return crashRepository.findByMotif(command.motif()).flatMap(owner1 ->
//                                Mono.just(!crash.getCrashCode().equals(owner1.getCrashCode())));
//                    else return Mono.just(false);
//                });
//            } return Mono.just(false);
//        });
//    }

    @Override
    public Mono<String> getCode() {
        return crashRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("C1S1000000000");}
            return crashRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generateCrashCode(last.getCrashCode()))
                    .defaultIfEmpty("C1S1000000000");
        });
    }
}
