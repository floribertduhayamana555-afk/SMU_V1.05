package com.smu.league.role.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "Role response")
public record RoleResponse (
        String roleId, String roleCode, String roleName,String description
        , List<String> permissions
) implements Serializable {}
