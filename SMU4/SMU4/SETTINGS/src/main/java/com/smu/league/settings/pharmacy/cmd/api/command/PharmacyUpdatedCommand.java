package com.smu.league.settings.pharmacy.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Pharmacy updated command")
public record PharmacyUpdatedCommand(
        @NotNull(message = "Ne doit pas être nul")
        @Pattern(regexp = "^[A-Z0-9]{6,}$", message = "Ce champ doit avoir entre 6 et 60 caractères!")
        String code,
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "Le nom doit contenir entre 2 et 100 caractères (lettres, chiffres, espaces, apostrophes et tirets autorisés).")
        String pharmacyName,
        String nickname,
        String ownerCode,
        String ownerFullname,
        String address,
        String routeNo,
        String houseNo,
        String phoneNo,
        String nif,
        String rc,
        String user) implements Serializable {
}
