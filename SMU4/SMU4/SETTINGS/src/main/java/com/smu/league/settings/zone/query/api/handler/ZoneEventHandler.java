package com.smu.league.settings.zone.query.api.handler;

import com.smu.league.settings.zone.cmd.api.command.ZoneUpdatedCommand;
import com.smu.league.settings.zone.core.model.Zone;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface ZoneEventHandler {
    Mono<Zone> update(ZoneUpdatedCommand command);
}
