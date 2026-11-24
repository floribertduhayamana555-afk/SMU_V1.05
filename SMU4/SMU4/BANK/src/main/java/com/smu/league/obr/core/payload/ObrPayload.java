package com.smu.league.obr.core.payload;

import com.smu.league.obr.cmd.api.command.ObrCreatedCommand;
import com.smu.league.obr.cmd.api.command.ObrUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ObrPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(ObrCreatedCommand command);

    Mono<Boolean> updateException(ObrUpdatedCommand command);

    Mono<String> getCode();
}
