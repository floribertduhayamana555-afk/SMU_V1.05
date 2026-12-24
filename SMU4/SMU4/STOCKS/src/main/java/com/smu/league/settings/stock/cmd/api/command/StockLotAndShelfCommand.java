package com.smu.league.settings.stock.cmd.api.command;
import java.io.Serializable;

public record StockLotAndShelfCommand(
        String lot,
        String shelf
) implements Serializable {}
