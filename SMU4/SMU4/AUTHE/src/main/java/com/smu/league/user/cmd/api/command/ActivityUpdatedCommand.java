package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "ActivityUpdatedCommands")
public record ActivityUpdatedCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only") String activityCode,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String activityName
) implements Serializable {
}

