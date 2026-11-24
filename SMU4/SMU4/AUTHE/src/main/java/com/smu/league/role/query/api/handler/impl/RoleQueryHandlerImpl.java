package com.smu.league.role.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.role.core.model.Role;
import com.smu.league.role.core.payload.RolePayload;
import com.smu.league.role.core.util.Permissions;
import com.smu.league.role.query.api.handler.RoleQueryHandler;
import com.smu.league.role.query.api.repository.RoleRepository;
import com.smu.league.role.query.api.response.NameResponse;
import com.smu.league.role.query.api.response.RoleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleQueryHandlerImpl implements RoleQueryHandler {

    private final RoleRepository roleRepository;
    private final RolePayload rolePayload;

    @Override
    public Flux<RoleResponse> findAllRole() {
        return roleRepository.findAll().flatMap(this::getRole).skip(1);
    }

    @Override
    public Mono<RoleResponse> findRoleByCode(GetByCodeQuery query) {
        return roleRepository.findByRoleCode(query.code()).flatMap(this::getRole);
    }

    @Override
    public Mono<List<NameResponse>> getAllPermissionsNames() {
        // On utilise la liste centralisée dans Permissions.java
        List<NameResponse> permissions = Permissions.getAllPermissions().stream()
                .map(NameResponse::new)
                .toList();

        return Mono.just(permissions);
    }

    private Mono<RoleResponse> getRole(Role role) {
        return Mono.just(new RoleResponse(role.getRoleId(), role.getRoleCode(), role.getRoleName(),
                role.getDescription(),
                rolePayload.stringToList(role.getPermissions())
        ));
    }
}