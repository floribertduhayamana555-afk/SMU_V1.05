package com.smu.league.operations.operation.query.api.response;

import java.io.Serializable;

public record OperationResponse(
        String operationId,
        String operationCode,
        String operationName,
        String oldValue,
        String newValue,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String username,
        String status,
        String createdDate,
        String createdAt,
        String createdMonth,
        String createdYear
) implements Serializable {
}
