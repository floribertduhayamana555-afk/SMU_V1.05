package com.smu.league.closure.core.payload;

import com.smu.league.closure.cmd.api.command.ClosureCreatedCommand;
import com.smu.league.closure.cmd.api.command.ClosureUpdatedCommand;
import com.smu.league.crash.cmd.api.command.CrashClosedCommand;
import reactor.core.publisher.Mono;

public interface ClosurePayload {
    void regexpCode(String textCode);


    Mono<Boolean> createException(CrashClosedCommand command);

    Mono<Boolean> updateException(ClosureUpdatedCommand command);

    Mono<String> getCode();
}
