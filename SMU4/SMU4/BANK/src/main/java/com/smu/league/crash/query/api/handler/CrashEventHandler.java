package com.smu.league.crash.query.api.handler;

import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import com.smu.league.crash.cmd.api.command.CrashUpdatedCommand;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import reactor.core.publisher.Mono;

public interface CrashEventHandler {
    Mono<?> create(CrashCreatedCommand command);

    Mono<Crash> update(CrashUpdatedCommand command);

    Mono<Crash> close(CrashClosedCommand command);
}
