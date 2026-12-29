package com.smu.league.controls.control.query.api.handler;

import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
import com.smu.league.controls.control.core.model.Control;
import com.smu.league.controls.control.query.api.dto.LookupControlResponse;
import com.smu.league.controls.control.query.api.response.ControlResponse;
import com.smu.league.feign.cmd.UpdateStatusCommand;
import reactor.core.publisher.Mono;

public interface ControlEventHandler {
    Mono<LookupControlResponse> create(ControlCreatedCommand command);

    Mono<Control> update(ControlUpdatedCommand command);

    Mono<Control> disable(UpdateStatusCommand command);

    Mono<Control> enable(UpdateStatusCommand command);

    Mono<Void> deleteAll();
}
