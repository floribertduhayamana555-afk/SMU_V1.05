package com.smu.league.bankAccountWithdraw.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "BankAccountWithdrawAnalyseResponse")
public record BankAccountWithdrawAnalyseResponse(

    @Schema(description = "KPIs globaux de la période")
    GlobalKpi globalKpi,

    @Schema(description = "Analyse par statut")
    List<StatusStat> statusStats,

    @Schema(description = "Top pharmacies par montant de retraits")
    List<PharmaStat> topPharmas,

    @Schema(description = "Évolution temporelle (par jour/mois)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    public record GlobalKpi(
        String totalWithdraws,
        double totalAmount,
        double averageWithdrawAmount,
        double maxWithdrawAmount,
        double minWithdrawAmount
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
        String withdrawCount,
        double totalAmount,
        double percentageOfTotal
    ) {}

    public record TimelineStat(
        String period,
        String withdrawCount,
        double totalAmount
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}
