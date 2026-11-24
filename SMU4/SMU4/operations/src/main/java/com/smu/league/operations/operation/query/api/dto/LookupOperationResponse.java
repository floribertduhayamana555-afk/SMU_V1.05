package com.smu.league.operations.operation.query.api.dto;

import com.smu.league.operations.operation.query.api.response.OperationResponse;

import java.io.Serializable;

public record LookupOperationResponse(
        boolean success,
        OperationResponse operationResponse
) implements Serializable {
}
