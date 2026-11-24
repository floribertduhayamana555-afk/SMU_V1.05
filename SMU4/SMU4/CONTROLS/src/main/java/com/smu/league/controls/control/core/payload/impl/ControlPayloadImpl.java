package com.smu.league.controls.control.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
import com.smu.league.controls.control.core.payload.ControlPayload;
import com.smu.league.controls.control.query.api.repository.ControlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class ControlPayloadImpl implements ControlPayload {
    private final ControlRepository controlRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(ControlCreatedCommand command) {
        return controlRepository.existsByControlName(command.controlName());
    }

    @Override
    public Mono<Boolean> updateException(ControlUpdatedCommand command) {
        return controlRepository.findByControlCode(command.code()).flatMap(control -> {
            if (control != null) {
                return controlRepository.existsByControlName(command.controlName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return controlRepository.findByControlName(command.controlName()).flatMap(owner1 ->
                                Mono.just(!control.getControlCode().equals(owner1.getControlCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return controlRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("C1L1000000000");}
            return controlRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateControlCode(last.getControlCode()))
                    .defaultIfEmpty("C1L1000000000");
        });
    }
}
