package com.smu.league.settings.pharmacy.core.payload.impl;

import com.smu.league.feign.common.CODE;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyCreatedCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedAddressCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedCommand;
import com.smu.league.settings.pharmacy.core.payload.PharmacyPayload;
import com.smu.league.settings.pharmacy.query.api.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class PharmacyPayloadImpl implements PharmacyPayload {
    private final PharmacyRepository pharmacyRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(PharmacyCreatedCommand command) {
        return pharmacyRepository.existsByPharmacyName(command.pharmacyName());
    }

    @Override
    public Mono<Boolean> updateException(PharmacyUpdatedCommand command) {
        return pharmacyRepository.findByPharmacyCode(command.code()).flatMap(pharmacy -> {
            if (pharmacy != null) {
                return pharmacyRepository.existsByPharmacyName(command.pharmacyName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return pharmacyRepository.findByPharmacyName(command.pharmacyName()).flatMap(owner1 ->
                                Mono.just(!pharmacy.getPharmacyCode().equals(owner1.getPharmacyCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<Boolean> updateAddressException(PharmacyUpdatedAddressCommand command) {
        return pharmacyRepository.findByPharmacyCode(command.code()).flatMap(pharmacy -> {
            if (pharmacy != null) {
                return Mono.just(false);
            }
            return Mono.just(true);
        });
    }

    @Override
    public Mono<String> getCode() {
        return pharmacyRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("P1Y1000000000");
            }
            return pharmacyRepository.findByCodeDesc()
                    .next()
                    .map(last -> CODE.generatePharmacyCode(last.getPharmacyCode()))
                    .defaultIfEmpty("P1Y1000000000");
        });
    }
}
