package com.smu.league.crash.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Crash updated commands")
public record CrashUpdatedCommand(

        String code,
        String motif,
        double amount,
        String pharmacyCode,
        String pharmacyName,
        String username,
        double physicalAmount
) implements Serializable {}
