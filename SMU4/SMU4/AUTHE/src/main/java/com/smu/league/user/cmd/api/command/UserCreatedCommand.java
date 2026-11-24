package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.codec.multipart.FilePart;

import java.io.Serializable;
import java.util.List;

@Schema(name = "User Created Command dd")
public record UserCreatedCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String fullName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(SGG000|SGG001|SGG002)$", message = "Gender must be male or female")
        String gender,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String citizenType,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9-/.]*$", message = "This field must have between 1 and 50 characters") @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9-/.]*$", message = "This field must have between 1 and 50 characters")
        String citizenNo,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{2,}$", message = "This field must consist of 2 to 50 uppercase letters and digits only")
        String postName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String postDescription,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{2,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String villageName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String countryCode,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String countryName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String province,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String commune,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String zone,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String quarter,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String streetName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9 ]{1,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String streetNo,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Za-z0-9 -/:.]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String birthday,
        @Pattern(regexp = "^[A-Za-z0-9._%+-]{1,30}@[A-Za-z0-9.-]{1,20}\\.[A-Za-z]{2,10}$", message = "Invalid email format (e.g., user@domain.com)")
        String email,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[0-9 -/+:.]{5,}$", message = "Invalid format")
        String phoneNo,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String civilState,
//        @NotNull(message = "This field is required") @Pattern(regexp = "^[0-9]{5,}$", message = "This field must consist of 5 to 50 uppercase   digits only")
//        String nif,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Za-z0-9 -/:.]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String membershipDate,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String username,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.")
        String password,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, one digit, and one special character among: ! @ # $ % & *. Spaces are not allowed.")
        String password1,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{2,}$", message = "This field must consist of 2 to 50 uppercase letters and digits only")
        String staffName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String staffTypeCode,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String staffTypeName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Za-z0-9 -/:.]{5,}$", message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String representativeDate,

        FilePart photos, List<FilePart> levelStudyDocs,
        List<FilePart> skillsDocs,
        List<FilePart> serviceAttestatDocs,
        @NotNull(message = "This field is required") @Pattern(regexp = "^\\d+$", message = "Invalid format. Enter an integer without point or comma (e.g., 100)")
        String totalHouseHolds,
        @NotNull(message = "This field is required") @Pattern(regexp = "^\\d+$", message = "Invalid format. Enter an integer without point or comma (e.g., 100)")
        String smuParticipatingHouseHolds,
        @NotNull(message = "This field is required") @Pattern(regexp = "^\\d+$", message = "Invalid format. Enter an integer without point or comma (e.g., 100)")
        String malePopulation,
        @NotNull(message = "This field is required") @Pattern(regexp = "^\\d+$", message = "Invalid format. Enter an integer without point or comma (e.g., 100)")
        String femalePopulation,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,50}$", message = "This field must contain between 2 and 50 characters (spaces, apostrophes and hyphens allowed, digits allowed).")
        String issuedBy,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9_]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String villageCategoryName,
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only")
        String villageCategoryCode

) implements Serializable {
}