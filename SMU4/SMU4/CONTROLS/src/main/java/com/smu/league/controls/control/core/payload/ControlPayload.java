package com.smu.league.controls.control.core.payload;

import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ControlPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(ControlCreatedCommand command);

    Mono<Boolean> updateException(ControlUpdatedCommand command);

    Mono<String> getCode();
}
