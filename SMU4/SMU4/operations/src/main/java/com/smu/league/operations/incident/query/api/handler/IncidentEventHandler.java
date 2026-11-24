package com.smu.league.operations.incident.query.api.handler;

import com.smu.league.operations.incident.cmd.api.command.CreateIncidentCommand;
import com.smu.league.operations.incident.cmd.api.command.UpdateIncidentCommand;
import com.smu.league.operations.incident.cmd.api.command.UpdateStatusCommand;
import com.smu.league.operations.incident.core.model.Incident;
import reactor.core.publisher.Mono;

public interface IncidentEventHandler {

    Mono<Incident> create(CreateIncidentCommand command);

    Mono<Incident> update(UpdateIncidentCommand command);

    Mono<Incident> disable(UpdateStatusCommand command);

    Mono<Incident> enable(UpdateStatusCommand command);
}
