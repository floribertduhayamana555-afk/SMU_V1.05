package com.smu.league.settings.stock.cmd.api.command;
import java.io.Serializable;

public record UpdateStockByShelfCommand(
        String shelfCode,
        String pharmaCode,
        String drugCode,
        double qty,
        String username
) implements Serializable {}
