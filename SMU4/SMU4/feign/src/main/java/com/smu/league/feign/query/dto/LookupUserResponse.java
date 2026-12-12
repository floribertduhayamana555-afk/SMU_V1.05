package com.smu.league.feign.query.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup user account response")
public record LookupUserResponse(boolean success, UserResponse userResponse) implements Serializable {}
