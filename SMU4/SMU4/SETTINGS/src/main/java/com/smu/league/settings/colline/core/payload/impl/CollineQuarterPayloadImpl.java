package com.smu.league.settings.colline.core.payload.impl;

import com.smu.league.settings.colline.cmd.api.command.CollineQuarterUpdatedCommand;
import com.smu.league.settings.colline.core.payload.CollineQuarterPayload;
import com.smu.league.settings.colline.query.api.repository.CollineQuarterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class CollineQuarterPayloadImpl implements CollineQuarterPayload {
    private final CollineQuarterRepository collineQuarterRepository;

    @Override
    public void regexpCode(String textId) {
        String regexpTextCode = "^[a-z0-9]{36}$";
        if (!Pattern.matches(regexpTextCode, textId)) {
            throw new IllegalArgumentException("L'identifiant doit contenir uniquement des lettres minuscules et des chiffres, et avoir 36 caractères.");
        }
    }

    @Override
    public Mono<Boolean> updateException(CollineQuarterUpdatedCommand command) {
        return collineQuarterRepository.findByCollineQuarterId(command.collineQuarterId()).flatMap(collineQuarter -> {
            if (collineQuarter != null) {
                return collineQuarterRepository.existsByCollineQuarterName(command.collineQuarterName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return collineQuarterRepository.findByCollineQuarterName(command.collineQuarterName()).flatMap(owner1 ->
                                Mono.just(!collineQuarter.getCollineQuarterId().equals(owner1.getCollineQuarterId())));
                    else return Mono.just(false);
                });
            }
            return Mono.just(false);
        });
    }
}
