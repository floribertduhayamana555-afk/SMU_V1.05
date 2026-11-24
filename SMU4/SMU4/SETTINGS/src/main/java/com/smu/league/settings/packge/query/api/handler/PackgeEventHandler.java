package com.smu.league.settings.packge.query.api.handler;

import com.smu.league.settings.packge.cmd.api.command.PackgeCreatedCommand;
import com.smu.league.settings.packge.cmd.api.command.PackgeUpdatedCommand;
import com.smu.league.settings.packge.core.model.Packge;
import reactor.core.publisher.Mono;

public interface PackgeEventHandler {
    Mono<?> create(PackgeCreatedCommand command);

    Mono<Packge> update(PackgeUpdatedCommand command);
}
