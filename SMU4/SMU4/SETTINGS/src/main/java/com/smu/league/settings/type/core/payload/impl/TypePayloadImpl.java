package com.smu.league.settings.type.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.settings.type.cmd.api.command.TypeCreatedCommand;
import com.smu.league.settings.type.cmd.api.command.TypeUpdatedCommand;
import com.smu.league.settings.type.core.payload.TypePayload;
import com.smu.league.settings.type.query.api.repository.TypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class TypePayloadImpl implements TypePayload {
    private final TypeRepository typeRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(TypeCreatedCommand command) {
        return typeRepository.existsByTypeName(command.typeName());
    }

    @Override
    public Mono<Boolean> updateException(TypeUpdatedCommand command) {
        return typeRepository.findByTypeCode(command.code()).flatMap(type -> {
            if (type != null) {
                return typeRepository.existsByTypeName(command.typeName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return typeRepository.findByTypeName(command.typeName()).flatMap(owner1 -> Mono.just(!type.getTypeCode().equals(owner1.getTypeCode())));
                    else return Mono.just(false);
                });
            }
            return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return typeRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("T1E1000000000");
            }
            return typeRepository.findByCodeDesc().next().map(last -> CODE.generateTypeCode(last.getTypeCode())).defaultIfEmpty("T1E1000000000");
        });
    }
}
