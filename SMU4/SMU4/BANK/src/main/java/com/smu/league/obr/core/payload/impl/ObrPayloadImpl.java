package com.smu.league.obr.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.obr.cmd.api.command.ObrCreatedCommand;
import com.smu.league.obr.cmd.api.command.ObrUpdatedCommand;
import com.smu.league.obr.core.payload.ObrPayload;
import com.smu.league.obr.query.api.repository.ObrRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class ObrPayloadImpl implements ObrPayload {
    private final ObrRepository obrRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(ObrCreatedCommand command) {
        return obrRepository.existsByCollectorFullname(command.collectorFullname());
    }

    @Override
    public Mono<Boolean> updateException(ObrUpdatedCommand command) {
        return obrRepository.findByObrCode(command.code()).flatMap(obr -> {
            if (obr != null) {
                return obrRepository.existsByCollectorFullname(command.collectorFullname()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return obrRepository.findByCollectorFullname(command.collectorFullname()).flatMap(owner1 ->
                                Mono.just(!obr.getObrCode().equals(owner1.getObrCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return obrRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("O1R1000000000");}
            return obrRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateObrCode(last.getObrCode()))
                    .defaultIfEmpty("O1R1000000000");
        });
    }
}
