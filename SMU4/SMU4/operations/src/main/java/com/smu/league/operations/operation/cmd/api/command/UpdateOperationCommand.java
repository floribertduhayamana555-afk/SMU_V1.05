package com.smu.league.operations.operation.cmd.api.command;

import java.io.Serializable;

public record UpdateOperationCommand(

        String operationCode,
        String operationName,
        String oldValue,
        String newValue,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String username

) implements Serializable {
}
