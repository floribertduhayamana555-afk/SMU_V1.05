package com.smu.league.settings.colline.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "CollineQuarter updated command")
public record CollineQuarterUpdatedCommand(
        @NotNull(message = "Ce champ est obligatoire")
        String collineQuarterId,
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "Le nom doit contenir entre 2 et 100 caractères (lettres, chiffres, espaces, apostrophes et tirets autorisés).")
        String collineQuarterName) implements Serializable {
}
