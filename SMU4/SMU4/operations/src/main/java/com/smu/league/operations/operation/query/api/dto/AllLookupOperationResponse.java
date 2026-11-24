package com.smu.league.operations.operation.query.api.dto;

import com.smu.league.operations.operation.query.api.response.OperationResponse;

import java.io.Serializable;
import java.util.List;

public record AllLookupOperationResponse(
        boolean success,
        List<OperationResponse> operationResponses
) implements Serializable {
}
