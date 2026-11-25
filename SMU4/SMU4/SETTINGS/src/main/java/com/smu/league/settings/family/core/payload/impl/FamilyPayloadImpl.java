package com.smu.league.settings.family.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.settings.family.cmd.api.command.FamilyCreatedCommand;
import com.smu.league.settings.family.cmd.api.command.FamilyUpdatedCommand;
import com.smu.league.settings.family.core.payload.FamilyPayload;
import com.smu.league.settings.family.query.api.repository.FamilyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class FamilyPayloadImpl implements FamilyPayload {
    private final FamilyRepository familyRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(FamilyCreatedCommand command) {
        return familyRepository.existsByFamilyName(command.familyName());
    }

    @Override
    public Mono<Boolean> updateException(FamilyUpdatedCommand command) {
        return familyRepository.findByFamilyCode(command.code()).flatMap(family -> {
            if (family != null) {
                return familyRepository.existsByFamilyName(command.familyName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return familyRepository.findByFamilyName(command.familyName()).flatMap(owner1 ->
                                Mono.just(!family.getFamilyCode().equals(owner1.getFamilyCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }




    @Override
    public Mono<String> getCode() {
        return familyRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("F1Y1000000000");
            }
            return familyRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generateFamilyCode(last.getFamilyCode()))
                    .defaultIfEmpty("F1Y1000000000");
        });
    }


}
