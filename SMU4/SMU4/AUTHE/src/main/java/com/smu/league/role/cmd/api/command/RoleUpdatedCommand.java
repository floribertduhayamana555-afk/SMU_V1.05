package com.smu.league.role.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;
import java.util.List;

@Schema(name = "Role updated command")
public record RoleUpdatedCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^[a-z0-9-]{36}$", message = "This field must consist of exactly 36 lowercase letters and digits (a-z, 0-9)") @Schema(description = "Identifier", example = "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8")
        String roleId,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9_]{2,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String roleName,
        List<@NotNull(message = "This field is required") @Pattern(regexp = "^[A-Za-z0-9_:]{2,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
                String> permissions
) implements Serializable {
}


