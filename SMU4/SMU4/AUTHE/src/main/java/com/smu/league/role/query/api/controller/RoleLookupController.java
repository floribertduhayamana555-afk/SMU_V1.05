package com.smu.league.role.query.api.controller;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.role.query.api.dto.AllLookupNameResponse;
import com.smu.league.role.query.api.dto.AllLookupRoleResponse;
import com.smu.league.role.query.api.dto.LookupRoleResponse;
import com.smu.league.role.query.api.handler.RoleQueryHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/auth/role/lookup-role/")
@Tag(name = "Role", description = "Data REST API for role resource")
public class RoleLookupController {
    private final RoleQueryHandler roleQueryHandler;


    @Operation(summary = "Retrieve data roles")
    @GetMapping(path = "get-roles", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupRoleResponse>> show () {
        return roleQueryHandler.findAllRole()
                .collectList()
                .map(roleResponses ->
                        new AllLookupRoleResponse(true, roleResponses))
                .map(ResponseEntity::ok);
    }




    @Operation(summary = "Retrieve data role by code")
    @PutMapping(path = "get-role-by-code", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<LookupRoleResponse>> getByCode (@Valid @RequestBody GetByCodeQuery query) {
        return roleQueryHandler.findRoleByCode(query)
                .map(roleResponses ->
                        new LookupRoleResponse(true, roleResponses))
                .map(ResponseEntity::ok);
    }


    @Operation(summary = "Retrieve data permissions")
    @GetMapping(path = "get-permissions", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<AllLookupNameResponse>> showPermission() {
        return roleQueryHandler.getAllPermissionsNames()
                .map(permissions ->
                        new AllLookupNameResponse(true, permissions))
                .map(ResponseEntity::ok);
    }
}
