package com.smu.league.role.query.api.handler;

import com.smu.league.role.cmd.api.command.RoleCreatedCommand;
import com.smu.league.role.cmd.api.command.RoleUpdatedCommand;
import com.smu.league.role.core.model.Role;
import reactor.core.publisher.Mono;

public interface RoleEventHandler {
    Mono<Role> create(RoleCreatedCommand command);

    Mono<Role> update(RoleUpdatedCommand event);
}
