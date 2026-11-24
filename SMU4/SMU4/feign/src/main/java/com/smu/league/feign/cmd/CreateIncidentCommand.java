package com.smu.league.feign.cmd;

import java.io.Serializable;

public record CreateIncidentCommand(
        String incidentName,
        String productCode,
        String productName,
        double price,
        double qty,
        double amount,
//        String purchaseCode,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String username


) implements Serializable {
}
