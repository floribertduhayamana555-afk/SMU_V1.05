package com.smu.league.settings.zone.core.payload.impl;

import com.smu.league.settings.zone.cmd.api.command.ZoneUpdatedCommand;
import com.smu.league.settings.zone.core.payload.ZonePayload;
import com.smu.league.settings.zone.query.api.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ZonePayloadImpl implements ZonePayload {
    private final ZoneRepository zoneRepository;

    @Override
    public void regexpCode(String textId) {
        String regexpTextCode = "^[a-z0-9]{36}$";
        if (!Pattern.matches(regexpTextCode, textId)) {
            throw new IllegalArgumentException("L'identifiant doit contenir uniquement des lettres minuscules et des chiffres, et avoir 36 caractères.");
        }
    }

    @Override
    public Mono<Boolean> updateException(ZoneUpdatedCommand command) {
        return zoneRepository.findByZoneId(command.zoneId()).flatMap(zone -> {
            if (zone != null) {
                return zoneRepository.existsByZoneName(command.zoneName()).flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists))
                        return zoneRepository.findByZoneName(command.zoneName()).flatMap(owner1 ->
                                Mono.just(!zone.getZoneId().equals(owner1.getZoneId())));
                    else return Mono.just(false);
                });
            }
            return Mono.just(false);
        });
    }
}
