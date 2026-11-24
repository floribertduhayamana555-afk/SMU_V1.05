package com.smu.league.feign.cmd;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Create Operation Command")
public record CreateOperationCommand(
        String operationName,
        String oldValue,
        String newValue,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String username)
implements Serializable{}
