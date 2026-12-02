package com.smu.league.settings.zone.query.api.handler.impl;

import com.smu.league.settings.zone.core.model.Zone;
import com.smu.league.settings.zone.query.api.handler.ZoneQueryHandler;
import com.smu.league.settings.zone.query.api.repository.ZoneRepository;
import com.smu.league.settings.zone.query.api.response.ZoneResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ZoneQueryHandlerImpl implements ZoneQueryHandler {
    private final ZoneRepository zoneRepository;

    @Override
    public Flux<ZoneResponse> findAll() {
        return zoneRepository.findAllOrdered()
                .flatMap(zone -> Mono.just(getZone(zone)));
    }

    @Override
    public Mono<ZoneResponse> findById(String zoneId) {
        return zoneRepository.findByZoneId(zoneId)
                .flatMap(zone -> Mono.just(getZone(zone)));
    }

    @Override
    public Flux<ZoneResponse> findByCommuneId(String communeId) {
        return zoneRepository.findByCommuneId(communeId)
                .flatMap(zone -> Mono.just(getZone(zone)));
    }

    private ZoneResponse getZone(Zone zone) {
        return new ZoneResponse(
                zone.getZoneId(),
                zone.getCommuneId(),
                zone.getZoneName()
        );
    }
}
