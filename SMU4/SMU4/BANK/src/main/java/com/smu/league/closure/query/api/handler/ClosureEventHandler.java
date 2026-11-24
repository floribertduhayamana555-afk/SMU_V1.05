package com.smu.league.closure.query.api.handler;

import com.smu.league.closure.cmd.api.command.ClosureCreatedCommand;
import com.smu.league.closure.cmd.api.command.ClosureUpdatedCommand;
import com.smu.league.closure.core.model.Closure;
import reactor.core.publisher.Mono;

public interface ClosureEventHandler {
    Mono<Closure> update(ClosureUpdatedCommand command);
}
