package com.smu.league.settings.pharmacy.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "PharmacyUpdatedAddressCommand")
public record PharmacyUpdatedAddressCommand(
        @NotNull(message = "Ne doit pas être nul")
        @Pattern(regexp = "^[A-Z0-9]{6,}$", message = "Ce champ doit avoir entre 6 et 60 caractères!")
        String code,
        String province,
        String commune,
        String zone,
        String quarter,
        String longitude,
        String latitude,
        String rayon,
        String addressName,
        String user
) implements Serializable {
}
