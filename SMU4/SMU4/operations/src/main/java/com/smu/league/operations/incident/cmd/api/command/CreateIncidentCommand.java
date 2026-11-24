package com.smu.league.operations.incident.cmd.api.command;

import java.io.Serializable;

public record CreateIncidentCommand(
        String incidentName,
        String productCode,
        String productName,
        double price,
        double qty,
        double amount,
        String purchaseCode,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String userCode,
        String username


) implements Serializable {
}
