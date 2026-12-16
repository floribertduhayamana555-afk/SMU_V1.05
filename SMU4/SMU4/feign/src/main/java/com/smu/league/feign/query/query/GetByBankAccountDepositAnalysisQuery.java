package com.smu.league.feign.query.query;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "GetByBankAccountDepositAnalysisQuery")
public record GetByBankAccountDepositAnalysisQuery(
        @Schema(description = "Statut") String status,
        @Schema(description = "Nom d'utilisateur") String username,
        @Schema(description = "Code de la pharmacie") String pharmacyCode,
        @Schema(description = "Date de début") String start,
        @Schema(description = "Date de fin") String end
) implements Serializable {}
