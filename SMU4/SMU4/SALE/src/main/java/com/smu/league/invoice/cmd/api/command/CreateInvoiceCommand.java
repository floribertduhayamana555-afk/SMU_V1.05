package com.smu.league.invoice.cmd.api.command;

import com.smu.league.invoicedet.cmd.api.command.CreateInvoiceDetCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.io.Serializable;
import java.util.List;

@Schema(name = "CreateInvoiceCommand")
public record CreateInvoiceCommand(
        @NotNull(message = "This field is required") @Pattern(regexp = "^[A-Z0-9]{3,}$", message = "This field must consist of 3 to 50 uppercase letters and digits only") @Schema(description = "Pharmacy code", example = "PHM001") String pharmaCode,
        @NotNull(message = "This field is required") @Pattern(regexp = "^(?=.*\\p{L})[\\p{L}0-9 '-]{2,100}$", message = "The name must contain between 2 and 100 characters (letters, digits, spaces, apostrophes and hyphens allowed).") @Schema(description = "Pharmacy name", example = "Pharmacie Centrale") String pharmaName,
        @NotNull(message = "This field is required") @Positive @Schema(description = "Amount", example = "1500.50") double amount,
        @NotNull(message = "This field is required") @Positive @Schema(description = "Quantity", example = "10") double qty,
        @NotNull(message = "This field must not be null") @Pattern(regexp = "^[A-Za-z0-9@.]{2,}$", message = "Username must have between 2 and 40 characters") @Schema(description = "Username", example = "Injira") String username,
        @NotNull(message = "This field is required") @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Invalid date format, use yyyy-MM-dd") @Schema(description = "Record date", example = "2026-11-22") String recordDate,
        @NotNull(message = "This field is required") @Schema(description = "Invoice details list") List<CreateInvoiceDetCommand> createInvoiceDetCommandList,
        String customerFullname,
        String customerPhone
) implements Serializable {}
