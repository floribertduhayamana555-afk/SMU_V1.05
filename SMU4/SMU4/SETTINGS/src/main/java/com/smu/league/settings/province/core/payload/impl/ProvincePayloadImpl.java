package com.smu.league.settings.province.core.payload.impl;

import com.smu.league.settings.province.cmd.api.command.ProvinceUpdatedCommand;
import com.smu.league.settings.province.core.payload.ProvincePayload;
import com.smu.league.settings.province.query.api.repository.ProvinceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ProvincePayloadImpl implements ProvincePayload {
    private final ProvinceRepository provinceRepository;

    @Override
    public void regexpCode(String textId) {
        String regexpTextCode = "^[a-z0-9]{36}$";
        if (!Pattern.matches(regexpTextCode, textId)) {
            throw new IllegalArgumentException("L'identifiant doit contenir uniquement des lettres minuscules et des chiffres, et avoir 36 caractères.");
        }
    }

    @Override
    public Mono<Boolean> updateException(ProvinceUpdatedCommand command) {
        return provinceRepository.findByProvinceId(command.provinceId()).flatMap(province -> {
            if (province != null) {
                return provinceRepository.existsByProvinceName(command.provinceName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return provinceRepository.findByProvinceName(command.provinceName()).flatMap(owner1 ->
                                Mono.just(!province.getProvinceId().equals(owner1.getProvinceId())));
                    else return Mono.just(false);
                });
            }
            return Mono.just(false);
        });
    }
}
