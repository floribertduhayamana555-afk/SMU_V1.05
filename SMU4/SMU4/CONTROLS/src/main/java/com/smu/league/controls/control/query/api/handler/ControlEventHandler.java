package com.smu.league.controls.control.query.api.handler;

import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
import com.smu.league.controls.control.core.model.Control;
import reactor.core.publisher.Mono;

public interface ControlEventHandler {
    Mono<?> create(ControlCreatedCommand command);

    Mono<Control> update(ControlUpdatedCommand command);

    Mono<Void> deleteAll();
}
