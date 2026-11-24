package com.smu.league.settings.type.core.payload;

import com.smu.league.settings.type.cmd.api.command.TypeCreatedCommand;
import com.smu.league.settings.type.cmd.api.command.TypeUpdatedCommand;
import reactor.core.publisher.Mono;

public interface TypePayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(TypeCreatedCommand command);

    Mono<Boolean> updateException(TypeUpdatedCommand command);

    Mono<String> getCode();
}
