package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.codec.multipart.FilePart;

import java.io.Serializable;

@Schema(name = "User Updated Command")
public record UserUpdatedCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String userCode,
        @Pattern(regexp = "^[A-Za-z0-9@.]{2,}$", message = "Username must have between 2 and 40 characters")
        String username,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String userFullName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[0-9 -/+:.]{5,}$", message = "Invalid format")
        String mobileNo,
        @Pattern(regexp = "^[A-Za-z0-9._%+-]{1,30}@[A-Za-z0-9.-]{1,20}\\.[A-Za-z]{2,10}$", message = "Invalid email format (e.g., user@domain.com)")
        String email,
        @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String countryCode,
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String countryName,
        @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String pharmaCode,
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).")
        String pharmaName,
        @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String roleCode,
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '_-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String roleName,
        FilePart image
) implements Serializable {
}