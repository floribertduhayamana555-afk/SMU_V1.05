package com.smu.league.settings.supplier.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Supplier created command")
public record SupplierCreatedCommand(
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$",
                message = "Le nom doit contenir entre 2 et 100 caractères (lettres, chiffres, espaces, apostrophes et tirets autorisés).")
        String supplierName,
        String nickname,
        String phoneNo,
        String nif,
        String rc,
        String address,
        String routeNo,
        String houseNo
) implements Serializable {
}
