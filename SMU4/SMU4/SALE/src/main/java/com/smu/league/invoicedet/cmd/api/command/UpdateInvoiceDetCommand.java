package com.smu.league.invoicedet.cmd.api.command;


import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "UpdateInvoiceDetCommand")
public record UpdateInvoiceDetCommand(
        String invoiceDetCode,
        String drugCode,
        String drugName,
        double qty,
        double price,
        String username
) implements Serializable {}
