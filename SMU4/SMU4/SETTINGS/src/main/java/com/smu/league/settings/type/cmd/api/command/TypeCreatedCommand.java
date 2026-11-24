package com.smu.league.settings.type.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Type created command")
public record TypeCreatedCommand(
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$",
                message = "Le nom doit contenir entre 2 et 100 caractères (lettres, chiffres, espaces, apostrophes et tirets autorisés).")
        String typeName
) implements Serializable {
}
