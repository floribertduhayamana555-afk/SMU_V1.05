package com.smu.league.operations.incident.query.api.dto;

import com.smu.league.operations.incident.query.api.response.IncidentResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupIncidentResponse(
        boolean success,
        List<IncidentResponse> incidentResponses
) implements Serializable {
}
