package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Super UserIt Created Command")
public record SuperUserItCreatedCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "User full name", example = "Jean-Baptiste BITERE")
        String userFullName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$",
                message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String countryCode,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$",
                message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String countryName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[0-9 -/+:.]{5,}$", message = "Invalid format")
        String mobileNo,
        @Pattern(regexp = "^[A-Z0-9-/.]*$", message = "The identifier must have between 1 and 20 characters") @Schema(description = "Citizen identifier", example = "766.876/67578") @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9-/.]*$", message = "This field must have between 1 and 50 characters")
        String citizenNo,
        @Pattern(regexp = "^(MALE|FEMALE)$", message = "Gender must be male or female") @Schema(description = "Gender (MALE or FEMALE)", example = "MALE")
        String gender,
        @NotNull(message = "This field must not be null") @Pattern(regexp = "^[A-Za-z0-9@.]{2,}$",
                message = "Username must have between 2 and 40 characters")
        @Schema(description = "Username", example = "Injira")
        String username,
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$",
                message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.") @Schema(description = "Password",
                example = "Injira@2026")
        String password,
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.") @Schema(description = "Password confirmation", example = "Injira@2026")
        String verifyPassword,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Province", example = "BUJUMBURA")
        String province,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Commune", example = "Ntahangwa")
        String commune,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Zone", example = "Gihosha")
        String zone,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Quarter", example = "Quartier Kigobe")
        String quarter,
        @Pattern(regexp = "^[\\p{L}0-9, .'-]*$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Street name", example = "Avenue Nziza")
        String streetName,
        @Pattern(regexp = "^[\\p{L}0-9, .'-]*$", message = "This field must have between 2 and 60 characters!") @Schema(description = "Street number", example = "1")
        String streetNo,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Locality", example = "Lio")
        String locality
) implements Serializable {
}