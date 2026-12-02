package com.smu.league.settings.zone.query.api.handler.impl;

import com.smu.league.settings.zone.cmd.api.command.ZoneUpdatedCommand;
import com.smu.league.settings.zone.core.model.Zone;
import com.smu.league.settings.zone.query.api.handler.ZoneEventHandler;
import com.smu.league.settings.zone.query.api.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class ZoneEventHandlerImpl implements ZoneEventHandler {
    private final ZoneRepository zoneRepository;

    @Override
    public Mono<Zone> update(ZoneUpdatedCommand command) {
        return zoneRepository.findByZoneId(command.zoneId())
                .flatMap(existingZone -> {
                    existingZone.setZoneName(command.zoneName());
                    return zoneRepository.save(existingZone);
                });
    }
}
