package com.smu.league.settings.shelf.query.api.handler;

import com.smu.league.settings.shelf.cmd.api.command.ShelfCreatedCommand;
import com.smu.league.settings.shelf.cmd.api.command.ShelfUpdatedCommand;
import com.smu.league.settings.shelf.core.model.Shelf;
import reactor.core.publisher.Mono;

public interface ShelfEventHandler {
    Mono<?> create(ShelfCreatedCommand command);

    Mono<Shelf> update(ShelfUpdatedCommand command);
}
