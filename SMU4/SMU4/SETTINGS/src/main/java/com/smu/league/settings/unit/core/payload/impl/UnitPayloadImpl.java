package com.smu.league.settings.unit.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.settings.unit.cmd.api.command.UnitCreatedCommand;
import com.smu.league.settings.unit.cmd.api.command.UnitUpdatedCommand;
import com.smu.league.settings.unit.core.payload.UnitPayload;
import com.smu.league.settings.unit.query.api.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class UnitPayloadImpl implements UnitPayload {
    private final UnitRepository unitRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(UnitCreatedCommand command) {
        return unitRepository.existsByUnitName(command.unitName());
    }

    @Override
    public Mono<Boolean> updateException(UnitUpdatedCommand command) {
        return unitRepository.findByUnitCode(command.code()).flatMap(unit -> {
            if (unit != null) {
                return unitRepository.existsByUnitName(command.unitName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return unitRepository.findByUnitName(command.unitName()).flatMap(owner1 ->
                                Mono.just(!unit.getUnitCode().equals(owner1.getUnitCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return unitRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("U1T1000000000");
            }
            return unitRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generateUnitCode(last.getUnitCode()))
                    .defaultIfEmpty("U1T1000000000");
        });
    }
}
