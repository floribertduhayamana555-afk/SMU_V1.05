package com.smu.league.settings.stockDet.cmd.api.command;

import java.io.Serializable;

public record UpdateStockCommand(
        String pharmaCode,
        String drugCode,
        double qty,
        String username
) implements Serializable {}
