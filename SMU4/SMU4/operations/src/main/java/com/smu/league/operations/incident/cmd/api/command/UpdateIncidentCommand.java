package com.smu.league.operations.incident.cmd.api.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

public record UpdateIncidentCommand(
        String incidentCode,
        String incidentName,
        String productCode,
        String productName,
        double amount,
        String purchaseCode,
        String recordDate,
        String pharmaCode,
        String pharmaName,
        String userCode,
        String userFullname


) implements Serializable {
}
