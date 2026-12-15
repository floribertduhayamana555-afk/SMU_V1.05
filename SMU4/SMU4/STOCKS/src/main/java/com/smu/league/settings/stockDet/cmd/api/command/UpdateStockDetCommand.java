package com.smu.league.settings.stockDet.cmd.api.command;

import java.io.Serializable;

public record UpdateStockDetCommand(
        String pharmaCode,
        String drugCode,
        double qty,
        String username
) implements Serializable {}
