package com.smu.league.bankAccountDeposit.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "BankAccountDepositAnalyseResponse")
public record BankAccountDepositAnalyseResponse(

    @Schema(description = "KPIs globaux de la période")
    GlobalKpi globalKpi,

    @Schema(description = "Analyse par statut")
    List<StatusStat> statusStats,

    @Schema(description = "Top pharmacies par montant de dépôts")
    List<PharmaStat> topPharmas,

    @Schema(description = "Évolution temporelle (par jour/mois)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    public record GlobalKpi(
        String totalDeposits,
        double totalAmount,
        double averageDepositAmount,
        double maxDepositAmount,
        double minDepositAmount
    ) {}

    public record StatusStat(
        String status,
        String count,
        double totalAmount,
        double percentage
    ) {}

    public record PharmaStat(
        String pharmaCode,
        String pharmaName,
        String depositCount,
        double totalAmount,
        double percentageOfTotal
    ) {}

    public record TimelineStat(
        String period,
        String depositCount,
        double totalAmount
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}
