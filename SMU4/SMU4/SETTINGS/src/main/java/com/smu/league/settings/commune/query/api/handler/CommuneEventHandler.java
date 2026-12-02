package com.smu.league.settings.commune.query.api.handler;

import com.smu.league.settings.commune.cmd.api.command.CommuneUpdatedCommand;
import com.smu.league.settings.commune.core.model.Commune;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface CommuneEventHandler {
    Mono<Commune> update(CommuneUpdatedCommand command);
}
