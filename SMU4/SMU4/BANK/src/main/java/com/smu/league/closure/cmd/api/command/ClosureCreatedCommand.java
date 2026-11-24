package com.smu.league.closure.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Closure created command")
public record ClosureCreatedCommand(
        String username,
        double physicalAmount,
        String pharmacyCode,
        String pharmacyName) implements Serializable {
}
