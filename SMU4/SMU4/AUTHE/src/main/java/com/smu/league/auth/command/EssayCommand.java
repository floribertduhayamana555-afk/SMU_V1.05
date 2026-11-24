package com.smu.league.auth.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "EssayCommand")
public record EssayCommand(
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,40}$", message = "Ce champ doit contenir entre 2 et 40 caractères (espaces, apostrophes et tirets autorisés, et avec des chiffres).")
        String anyWord,

        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^[A-Z0-9-/.]*$", message = "Ce champ ne doit avoir de 1 jusqu'à 20 caracteres")
        String citizenNo,

        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(SGG000|SGG001|SGG002)$", message = "Le genre doit etre homme ou femme")
        String gender,

        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%&*.])[A-Za-z0-9!@#$%&*]{8,}$", message = "Il doit contenir au moins 8 caractères, dont une majuscule, une minuscule, un chiffre, et un caractère spécial parmi : ! @ # $ % & *. Les espaces ne sont pas autorisés.")
        String password,

        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^[A-Z0-9]{5,}$", message = "Ce champ doit être composé de 2 à 50 caractères majuscules et chiffre uniquement")
        String code,

        @NotNull(message = "Ce champ est obligatoire")
        @Min(value = 0, message = "Le montant doit être supérieur ou égal à 0")
        double cardAmount,



        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^\\d+$",
                message = "Format invalide. Saisissez un nombre entier sans point ni virgule (ex: 100)")
        @Schema(description = "Montant en euros", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
        String cardAmounttt

        ) implements Serializable {
}
