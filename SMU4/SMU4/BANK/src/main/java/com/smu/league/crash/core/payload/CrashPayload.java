package com.smu.league.crash.core.payload;

import com.smu.league.crash.cmd.api.command.CrashUpdatedCommand;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import reactor.core.publisher.Mono;

public interface CrashPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(CrashCreatedCommand command);

    Mono<Boolean> updateException(CrashUpdatedCommand command);

    Mono<String> getCode();
}
