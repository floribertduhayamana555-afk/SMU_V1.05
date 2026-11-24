package com.smu.league.settings.packge.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.settings.packge.cmd.api.command.PackgeCreatedCommand;
import com.smu.league.settings.packge.cmd.api.command.PackgeUpdatedCommand;
import com.smu.league.settings.packge.core.payload.PackgePayload;
import com.smu.league.settings.packge.query.api.repository.PackgeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class PackgePayloadImpl implements PackgePayload {
    private final PackgeRepository packageRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(PackgeCreatedCommand command) {
        return packageRepository.existsByPackageName(command.packageName());
    }

    @Override
    public Mono<Boolean> updateException(PackgeUpdatedCommand command) {
        return packageRepository.findByPackageCode(command.code()).flatMap(pkg -> {
            if (pkg != null) {
                return packageRepository.existsByPackageName(command.packageName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return packageRepository.findByPackageName(command.packageName()).flatMap(owner1 ->
                                Mono.just(!pkg.getPackageCode().equals(owner1.getPackageCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return packageRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("P1E1000000000");
            }
            return packageRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generatePackageCode(last.getPackageCode()))
                    .defaultIfEmpty("P1E1000000000");
        });
    }
}
