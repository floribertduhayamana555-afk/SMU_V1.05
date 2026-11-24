package com.smu.league.bankAccountWithdraw.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "BankAccountWithdraw updated commands")
public record BankAccountWithdrawUpdatedCommand(
        @NotNull(message = "Ne doit pas être nul")
        @Pattern(regexp = "^[A-Z0-9]{6,}$", message = "Ce champ doit avoir 6 et 60 caractères!")
        String code,
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "Le nom doit contenir entre 2 et 100 caractères (lettres, chiffres, espaces, apostrophes et tirets autorisés).")
        String motif,
        String transactionNo) implements Serializable {
}
