package com.smu.league.user.query.api.dto;

import com.smu.league.user.query.api.response.LogfailedResponse;

import java.io.Serializable;

public record LogfailedLookupResponse(
        boolean success,
        LogfailedResponse logfailedResponse
) implements Serializable {
}
