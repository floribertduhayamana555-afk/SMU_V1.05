package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "User Added Address Command")
public record UserAddedAddressCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only") String userCode,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String country,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String province,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String commune,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String zone,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String quarter,
//        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).") String ,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[0-9 -/+:.]{5,}$", message = "Invalid format") String mobileNo,
        @Pattern(regexp = "^[A-Za-z0-9._%+-]{1,30}@[A-Za-z0-9.-]{1,20}\\.[A-Za-z]{2,10}$", message = "Invalid email format (e.g., user@domain.com)") String email
) implements Serializable {
}