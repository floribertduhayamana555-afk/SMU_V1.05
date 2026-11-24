package com.smu.league.settings.packge.core.payload;

import com.smu.league.settings.packge.cmd.api.command.PackgeCreatedCommand;
import com.smu.league.settings.packge.cmd.api.command.PackgeUpdatedCommand;
import reactor.core.publisher.Mono;

public interface PackgePayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(PackgeCreatedCommand command);

    Mono<Boolean> updateException(PackgeUpdatedCommand command);

    Mono<String> getCode();
}
