package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.codec.multipart.FilePart;

import java.io.Serializable;

@Schema(name = "UserImageUpdatedCommand")
public record UserImageUpdatedCommand(
        @NotNull(message = "This field is required")
        @Pattern(regexp = "^[A-Z0-9]{5,}$",
                message = "This field must consist of 5 to 50 uppercase letters and digits only")
        String userCode,
        FilePart image
) implements Serializable {
}