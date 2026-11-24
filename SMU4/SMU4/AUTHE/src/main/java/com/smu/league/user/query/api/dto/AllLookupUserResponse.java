package com.smu.league.user.query.api.dto;

import com.smu.league.user.query.api.response.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup user account response")
public record AllLookupUserResponse(boolean success, List<UserResponse> userResponses) implements Serializable {}
