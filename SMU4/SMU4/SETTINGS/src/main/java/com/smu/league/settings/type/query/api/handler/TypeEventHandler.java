package com.smu.league.settings.type.query.api.handler;

import com.smu.league.settings.type.cmd.api.command.TypeCreatedCommand;
import com.smu.league.settings.type.cmd.api.command.TypeUpdatedCommand;
import com.smu.league.settings.type.core.model.Type;
import reactor.core.publisher.Mono;

public interface TypeEventHandler {
    Mono<?> create(TypeCreatedCommand command);

    Mono<Type> update(TypeUpdatedCommand command);
}
