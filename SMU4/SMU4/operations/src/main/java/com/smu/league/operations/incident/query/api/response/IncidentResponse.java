package com.smu.league.operations.incident.query.api.response;

import java.io.Serializable;

public record IncidentResponse(String incidentId,
                               String incidentCode,
                               String incidentName,
                               String productCode,
                               String productName,
                               double qty,
                               double price,
                               double amount,
                               String recordDate,
                               String pharmaCode,
                               String pharmaName,
                               String username,
                               String status,
                               String createdDate,
                               String createdAt,
                               String createdMonth,
                               String createdYear) implements Serializable {
}
