package com.smu.league.invoicedet.cmd.api.command;


import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;
@Schema(name = "CreateInvoiceDetCommand")
public record CreateInvoiceDetCommand(
        String drugCode,
        String drugName,
        double qty,
        double price
) implements Serializable {}
