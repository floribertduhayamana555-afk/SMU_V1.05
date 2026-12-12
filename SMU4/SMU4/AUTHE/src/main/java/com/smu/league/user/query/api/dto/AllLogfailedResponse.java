package com.smu.league.user.query.api.dto;

import com.smu.league.user.query.api.response.LogfailedResponse;

import java.io.Serializable;
import java.util.List;

public record AllLogfailedResponse(
        boolean success,
        List<LogfailedResponse> logfailedResponses
) implements Serializable {
}
