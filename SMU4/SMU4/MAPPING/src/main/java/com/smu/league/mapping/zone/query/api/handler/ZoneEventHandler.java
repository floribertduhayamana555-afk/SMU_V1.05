package com.smu.league.mapping.zone.query.api.handler;

import com.smu.league.mapping.zone.cmd.api.command.ZoneUpdatedCommand;
import com.smu.league.mapping.zone.core.model.Zone;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface ZoneEventHandler {
    Mono<Zone> update(ZoneUpdatedCommand command);
}
