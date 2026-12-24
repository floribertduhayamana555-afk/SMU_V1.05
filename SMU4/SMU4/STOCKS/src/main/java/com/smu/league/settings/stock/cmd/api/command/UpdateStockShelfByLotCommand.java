package com.smu.league.settings.stock.cmd.api.command;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "UpdateStockShelfByLotCommand")

public record UpdateStockShelfByLotCommand(
        String pharmaCode,
        String username,
        List<StockLotAndShelfCommand> stockLotAndShelfCommands
) implements Serializable {}
