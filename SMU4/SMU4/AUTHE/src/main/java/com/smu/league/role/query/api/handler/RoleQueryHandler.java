package com.smu.league.role.query.api.handler;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.role.query.api.response.NameResponse;
import com.smu.league.role.query.api.response.RoleResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RoleQueryHandler {
    Flux<RoleResponse> findAllRole();
    Mono<RoleResponse> findRoleByCode(GetByCodeQuery query);

    Mono<List<NameResponse>> getAllPermissionsNames();
}
