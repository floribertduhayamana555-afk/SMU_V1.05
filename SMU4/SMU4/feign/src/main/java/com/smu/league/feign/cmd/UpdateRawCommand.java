package com.smu.league.feign.cmd;

import java.io.Serializable;

public record UpdateRawCommand(
        String rawMaterialCode,
        String rawMaterialName,
        String perishableType,
        String expiration,
        String village,
        double qty,
        double amount
) implements Serializable {
}
