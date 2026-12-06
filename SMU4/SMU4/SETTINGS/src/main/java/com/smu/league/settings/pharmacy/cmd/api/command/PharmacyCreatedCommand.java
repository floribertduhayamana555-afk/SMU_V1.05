package com.smu.league.settings.pharmacy.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Pharmacy created command")
public record PharmacyCreatedCommand(
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "Le nom doit contenir entre 2 et 100 caractères (lettres, chiffres, espaces, apostrophes et tirets autorisés).")
        String pharmacyName,
        String nickname,
        String ownerCode,
        String ownerFullname,
        String province,
        String commune,
        String zone,
        String quarter,
        String longitude,
        String latitude,
        String rayon,
        String address,
        String routeNo,
        String houseNo,
        String phoneNo,
        String nif,
        String rc) implements Serializable {
}
