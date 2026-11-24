package com.smu.league.settings.stock.cmd.api.command;

import java.io.Serializable;

public record UpdateQtyStockCommand(
        String pharmaCode,
        String drugCode,
        double qty,
        String expiration,
        String username
) implements Serializable {}
