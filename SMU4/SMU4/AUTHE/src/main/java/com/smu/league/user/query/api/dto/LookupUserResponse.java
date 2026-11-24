package com.smu.league.user.query.api.dto;

import com.smu.league.user.query.api.response.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup user account response")
public record LookupUserResponse(boolean success, UserResponse userResponse) implements Serializable {}
