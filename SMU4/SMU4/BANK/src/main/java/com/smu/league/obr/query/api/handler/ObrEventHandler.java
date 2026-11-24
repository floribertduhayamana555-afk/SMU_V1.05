package com.smu.league.obr.query.api.handler;

import com.smu.league.obr.cmd.api.command.ObrCreatedCommand;
import com.smu.league.obr.cmd.api.command.ObrUpdatedCommand;
import com.smu.league.obr.core.model.Obr;
import reactor.core.publisher.Mono;

public interface ObrEventHandler {
    Mono<?> create(ObrCreatedCommand command);

    Mono<Obr> update(ObrUpdatedCommand command);
}
