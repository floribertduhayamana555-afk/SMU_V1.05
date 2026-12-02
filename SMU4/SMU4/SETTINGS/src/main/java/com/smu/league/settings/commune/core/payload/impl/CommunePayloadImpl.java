package com.smu.league.settings.commune.core.payload.impl;

import com.smu.league.settings.commune.cmd.api.command.CommuneUpdatedCommand;
import com.smu.league.settings.commune.core.payload.CommunePayload;
import com.smu.league.settings.commune.query.api.repository.CommuneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class CommunePayloadImpl implements CommunePayload {
    private final CommuneRepository communeRepository;

    @Override
    public void regexpCode(String textId) {
        String regexpTextCode = "^[a-z0-9]{36}$";
        if (!Pattern.matches(regexpTextCode, textId)) {
            throw new IllegalArgumentException("L'identifiant doit contenir uniquement des lettres minuscules et des chiffres, et avoir 36 caractères.");
        }
    }

    @Override
    public Mono<Boolean> updateException(CommuneUpdatedCommand command) {
        return communeRepository.findByCommuneId(command.communeId()).flatMap(commune -> {
            if (commune != null) {
                return communeRepository.existsByCommuneName(command.communeName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return communeRepository.findByCommuneName(command.communeName()).flatMap(owner1 ->
                                Mono.just(!commune.getCommuneId().equals(owner1.getCommuneId())));
                    else return Mono.just(false);
                });
            }
            return Mono.just(false);
        });
    }
}
