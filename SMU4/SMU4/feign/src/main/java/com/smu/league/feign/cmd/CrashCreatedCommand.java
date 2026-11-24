package com.smu.league.feign.cmd;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Crash created command")
public record CrashCreatedCommand(
        String motif,
        double amount,
        String pharmacyCode,
        String pharmacyName,
        String username
) implements Serializable {
}
