package com.smu.league.closure.query.api.handler;

import com.smu.league.closure.core.model.Closure;
import com.smu.league.crash.cmd.api.command.CloseUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ClosureEventHandler {
    Mono<Closure> update(CloseUpdatedCommand command);
}
