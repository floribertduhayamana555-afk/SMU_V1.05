package com.smu.league.settings.supplier.core.payload.impl;

import com.smu.league.feign.common.Code;
import com.smu.league.settings.supplier.cmd.api.command.SupplierCreatedCommand;
import com.smu.league.settings.supplier.cmd.api.command.SupplierUpdatedCommand;
import com.smu.league.settings.supplier.core.payload.SupplierPayload;
import com.smu.league.settings.supplier.query.api.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;


@Component
@RequiredArgsConstructor
public class SupplierPayloadImpl implements SupplierPayload {
    private final SupplierRepository supplierRepository;

    @Override
    public void regexpCode(String textCode) {
        String regexpTextCode = "^[A-Z0-9]{6,60}$";
        if (!Pattern.matches(regexpTextCode, textCode)) {
            throw new IllegalArgumentException("Le code doit contenir uniquement des lettres majuscules et des chiffres, et avoir entre 6 et 60 caractères.");
        }
    }

    @Override
    public Mono<Boolean> createException(SupplierCreatedCommand command) {
        return supplierRepository.existsBySupplierName(command.supplierName());
    }

    @Override
    public Mono<Boolean> updateException(SupplierUpdatedCommand command) {
        return supplierRepository.findBySupplierCode(command.code()).flatMap(supplier -> {
            if (supplier != null) {
                return supplierRepository.existsBySupplierName(command.supplierName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return supplierRepository.findBySupplierName(command.supplierName()).flatMap(owner1 ->
                                Mono.just(!supplier.getSupplierCode().equals(owner1.getSupplierCode())));
                    else return Mono.just(false);
                });
            } return Mono.just(false);
        });
    }

    @Override
    public Mono<String> getCode() {
        return supplierRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("S1R1000000000");
            }
            return supplierRepository.findByCodeDesc()
                    .next()
                    .map(last -> Code.generateSupplierCode(last.getSupplierCode()))
                    .defaultIfEmpty("S1R1000000000");
        });
    }
}
