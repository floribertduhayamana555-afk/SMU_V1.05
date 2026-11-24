package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "UpdatePasswordCommand")
public record UpdatePasswordCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String userCode,
//        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.")
        String oldPassword,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.")
        String newPassword,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.")
        String renewPassword
) implements Serializable {
}