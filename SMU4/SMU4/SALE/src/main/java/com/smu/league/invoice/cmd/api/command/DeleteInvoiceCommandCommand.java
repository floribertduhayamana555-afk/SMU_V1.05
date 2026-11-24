package com.smu.league.invoice.cmd.api.command;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

public record DeleteInvoiceCommandCommand(
        @NotBlank(message = "This field is required") String invoiceCommandId
) implements Serializable {}
