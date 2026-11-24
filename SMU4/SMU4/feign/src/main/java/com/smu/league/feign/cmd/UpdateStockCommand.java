package com.smu.league.feign.cmd;

import java.io.Serializable;

public record UpdateStockCommand(
        String pharmaCode,
        String drugCode,
        double qty,
        String username
) implements Serializable {}
