package com.smu.league.settings.stockDet.cmd.api.command;

import java.io.Serializable;

public record UpdateQtyStockDetCommand(
        String pharmaCode,
        String drugCode,
        double qty,
        String expiration,
        String username
) implements Serializable {}
