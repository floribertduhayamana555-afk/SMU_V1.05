package com.smu.league.settings.stockDet.cmd.api.command;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

public record DeleteStockDetCommand(
        @NotBlank(message = "This field is required") String stockId
) implements Serializable {}
