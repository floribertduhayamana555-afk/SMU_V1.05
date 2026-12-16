package com.smu.league.auth.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Mobile authenticate command")
public record LoginSignInCommand(
        @NotNull(message = "This field is required") @Schema(description = "username", example = "Injira") @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String username,
        @NotNull(message = "This field is required") @Schema(description = "password", example = "Injira@20261") @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.") String password) implements Serializable {
}
