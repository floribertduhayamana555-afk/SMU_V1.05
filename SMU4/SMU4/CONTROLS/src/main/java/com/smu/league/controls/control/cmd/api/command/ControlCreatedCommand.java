package com.smu.league.controls.control.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

@Schema(name = "Control created command")
public record ControlCreatedCommand(

        @NotNull(message = "This field must not be null") @Schema(description = "Start date", example = "2025-01-01")
        String periodStart,
        @NotNull(message = "This field must not be null") @Schema(description = "End date", example = "2027-12-31")
        String periodEnd,
        @NotNull(message = "This field must not be null") @Schema(description = "code pha", example = "P1Y1000000000")
        String pharmacyCode,
        String pharmacyName,
        @NotNull(message = "This field must not be null") @Schema(description = "Username", example = "Injira")
        String userName,
        String validatedAt,
        String observation
) implements Serializable {
}
