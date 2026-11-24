package com.smu.league.settings.shelf.core.payload;

import com.smu.league.settings.shelf.cmd.api.command.ShelfCreatedCommand;
import com.smu.league.settings.shelf.cmd.api.command.ShelfUpdatedCommand;
import reactor.core.publisher.Mono;

public interface ShelfPayload {
    void regexpCode(String textCode);

    Mono<Boolean> createException(ShelfCreatedCommand command);

    Mono<Boolean> updateException(ShelfUpdatedCommand command);

    Mono<String> getCode();
}
