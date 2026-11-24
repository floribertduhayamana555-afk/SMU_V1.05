package com.smu.league.settings.stock.cmd.api.command;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

public record DeleteStockCommand(
        @NotBlank(message = "This field is required") String stockId
) implements Serializable {}
