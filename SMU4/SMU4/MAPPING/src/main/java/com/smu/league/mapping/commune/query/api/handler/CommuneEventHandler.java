package com.smu.league.mapping.commune.query.api.handler;

import com.smu.league.mapping.commune.cmd.api.command.CommuneUpdatedCommand;
import com.smu.league.mapping.commune.core.model.Commune;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface CommuneEventHandler {
    Mono<Commune> update(CommuneUpdatedCommand command);
}
