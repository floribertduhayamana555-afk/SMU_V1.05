package com.smu.league.operations.incident.query.api.dto;

import com.smu.league.operations.incident.query.api.response.IncidentResponse;

import java.io.Serializable;

public record LookupIncidentResponse(
        boolean success,
        IncidentResponse incidentResponse
) implements Serializable {
}
