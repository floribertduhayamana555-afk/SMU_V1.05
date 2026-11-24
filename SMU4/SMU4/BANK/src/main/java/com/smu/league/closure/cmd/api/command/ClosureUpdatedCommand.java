package com.smu.league.closure.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Closure updated commands")
public record ClosureUpdatedCommand(
        String code,
        String username,
        double physicalAmount,
        String pharmaCode
        ) implements Serializable {
}
