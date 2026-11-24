package com.smu.league.role.query.api.handler.impl;

import com.smu.league.role.cmd.api.command.RoleCreatedCommand;
import com.smu.league.role.cmd.api.command.RoleUpdatedCommand;
import com.smu.league.role.core.model.Role;
import com.smu.league.role.core.payload.RolePayload;
import com.smu.league.role.query.api.handler.RoleEventHandler;
import com.smu.league.role.query.api.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@Component
@RequiredArgsConstructor
public class RoleEventHandlerImpl implements RoleEventHandler {
    private final RoleRepository roleRepository;
    private final RolePayload rolePayload;
    private final R2dbcEntityTemplate template;

    @Override
    public Mono<Role> create(RoleCreatedCommand command) {
        return rolePayload.getCode().flatMap(code -> {
            var role = Role.builder()
                    .roleId(UUID.randomUUID().toString())
                    .roleCode(code)
                    .description(command.description())
                    .roleName(command.roleName())
                    .permissions("")
                    .build();
            return template.insert(role);
        });
    }

    @Override
    public Mono<Role> update(RoleUpdatedCommand request) {
        return roleRepository.findById(request.roleId())
                .flatMap(role -> rolePayload.listToString(request.permissions())
                    .flatMap(permissions -> {
                        role.setPermissions(permissions);
                        role.setRoleName(request.roleName());
//                        role.setDescription(request.description());
                        return roleRepository.save(role);
                    }));
    }
}
