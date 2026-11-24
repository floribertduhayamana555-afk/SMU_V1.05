package com.smu.league.role.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Role created command")
public record RoleCreatedCommand(
         @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9_]{2,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
         String roleName,
         @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Za-z0-9_]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
         String description

) implements Serializable {
}

