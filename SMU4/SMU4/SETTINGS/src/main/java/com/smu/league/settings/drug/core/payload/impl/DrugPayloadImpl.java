package com.smu.league.settings.drug.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.settings.drug.cmd.api.command.DrugCreatedCommand;
import com.smu.league.settings.drug.cmd.api.command.DrugUpdatedCommand;
import com.smu.league.settings.drug.core.payload.DrugPayload;
import com.smu.league.settings.drug.query.api.repository.DrugRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class DrugPayloadImpl implements DrugPayload {
    private final DrugRepository drugRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(DrugCreatedCommand command) {
        return drugRepository.existsByDrugName(command.drugName());
    }

    @Override
    public Mono<Boolean> updateException(DrugUpdatedCommand command) {
        return drugRepository.findByDrugCode(command.code()).flatMap(drug -> {
            if (drug != null) {
                return drugRepository.existsByDrugName(command.drugName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return drugRepository.findByDrugName(command.drugName()).flatMap(owner1 ->
                                Mono.just(!drug.getDrugCode().equals(owner1.getDrugCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return drugRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("D1D1000000000");
            }
            return drugRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generateDrugCode(last.getDrugCode()))
                    .defaultIfEmpty("D1D1000000000");
        });
    }

}
